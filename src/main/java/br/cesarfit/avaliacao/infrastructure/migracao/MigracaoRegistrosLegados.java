package br.cesarfit.avaliacao.infrastructure.migracao;

import java.sql.Statement;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Copia, uma única vez, os registros antigos de avaliação, feedback, meta e progresso para as tabelas
 * dedicadas. As linhas originais permanecem em registro.
 */
@Component
public class MigracaoRegistrosLegados implements CommandLineRunner {
    private static final Logger LOG = LoggerFactory.getLogger(MigracaoRegistrosLegados.class);
    private static final String CARGA = "avaliacao-tabelas-dedicadas-v1";
    private static final String UNIDADE_PADRAO = "un";
    private static final Pattern DETALHE_META = Pattern.compile("(\\d+)\\|([^|]+)\\|(-?\\d+)");
    private static final Pattern DETALHE_PROGRESSO = Pattern.compile("Avaliação (\\d+) \\| (-?\\d+)%");

    private record Linha(Long id, String nome, String estado, String detalhe, double valor, Long referencia,
            String data) {
    }

    private record AvaliacaoMigrada(Long id, LocalDate data) {
    }

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transacao;

    public MigracaoRegistrosLegados(JdbcTemplate jdbc, PlatformTransactionManager gerenciador) {
        this.jdbc = jdbc;
        this.transacao = new TransactionTemplate(gerenciador);
    }

    @Override
    public void run(String... args) {
        jdbc.execute("CREATE TABLE IF NOT EXISTS cargas_iniciais (codigo VARCHAR(80) PRIMARY KEY)");
        transacao.executeWithoutResult(status -> migrar());
    }

    private void migrar() {
        Integer aplicada = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cargas_iniciais WHERE codigo = ?", Integer.class, CARGA);
        if (Integer.valueOf(1).equals(aplicada)) return;
        jdbc.update("INSERT INTO cargas_iniciais (codigo) VALUES (?)", CARGA);

        Map<Long, AvaliacaoMigrada> avaliacoes = new HashMap<>();
        Map<Long, TreeMap<Long, Long>> porAluno = new HashMap<>();
        migrarAvaliacoes(avaliacoes, porAluno);
        int ignorados = migrarFeedbacks(porAluno);
        Map<Long, Long> metas = new HashMap<>();
        ignorados += migrarMetas(avaliacoes, metas);
        ignorados += migrarProgressos(avaliacoes, metas);
        if (ignorados > 0) {
            LOG.warn("{} registro(s) antigo(s) não puderam ser migrados e continuam em registro", ignorados);
        }
    }

    private void migrarAvaliacoes(Map<Long, AvaliacaoMigrada> avaliacoes, Map<Long, TreeMap<Long, Long>> porAluno) {
        for (Linha antiga : ler("avaliacao")) {
            LocalDate data = data(antiga.data());
            Long id = inserir("INSERT INTO avaliacao (aluno_id, medida, unidade, valor, registrada_em)"
                    + " VALUES (?, ?, ?, ?, ?)",
                    antiga.referencia(), antiga.nome().strip(), UNIDADE_PADRAO, antiga.valor(), data);
            avaliacoes.put(antiga.id(), new AvaliacaoMigrada(id, data));
            porAluno.computeIfAbsent(antiga.referencia(), x -> new TreeMap<>()).put(antiga.id(), id);
        }
    }

    /** O feedback antigo pertencia ao aluno: passa para a última avaliação registrada antes dele. */
    private int migrarFeedbacks(Map<Long, TreeMap<Long, Long>> porAluno) {
        int ignorados = 0;
        for (Linha antigo : ler("feedback")) {
            var anterior = porAluno.getOrDefault(antigo.referencia(), new TreeMap<>()).lowerEntry(antigo.id());
            if (anterior == null) {
                ignorados++;
                continue;
            }
            inserir("INSERT INTO feedback (texto, avaliacao_id) VALUES (?, ?)",
                    antigo.nome().strip(), anterior.getValue());
        }
        return ignorados;
    }

    private int migrarMetas(Map<Long, AvaliacaoMigrada> avaliacoes, Map<Long, Long> metas) {
        int ignorados = 0;
        for (Linha antiga : ler("meta")) {
            Matcher detalhe = DETALHE_META.matcher(String.valueOf(antiga.detalhe()));
            AvaliacaoMigrada inicial = detalhe.matches() ? avaliacoes.get(Long.valueOf(detalhe.group(1))) : null;
            if (inicial == null) {
                ignorados++;
                continue;
            }
            double percentual = Double.parseDouble(detalhe.group(3));
            metas.put(antiga.id(), inserir("INSERT INTO meta_avaliacao (versao, aluno_id, medida, unidade,"
                    + " valor_inicial, valor_alvo, avaliacao_inicial_id, estado, percentual)"
                    + " VALUES (0, ?, ?, ?, ?, ?, ?, ?, ?)",
                    antiga.referencia(), antiga.nome().strip(), UNIDADE_PADRAO,
                    Double.parseDouble(detalhe.group(2)), antiga.valor(), inicial.id(),
                    percentual >= 100 ? "ATINGIDA" : "ATIVA", percentual));
        }
        return ignorados;
    }

    private int migrarProgressos(Map<Long, AvaliacaoMigrada> avaliacoes, Map<Long, Long> metas) {
        int ignorados = 0;
        for (Linha antigo : ler("progresso")) {
            Matcher detalhe = DETALHE_PROGRESSO.matcher(String.valueOf(antigo.detalhe()));
            AvaliacaoMigrada avaliacao = detalhe.matches() ? avaliacoes.get(Long.valueOf(detalhe.group(1))) : null;
            Long metaId = metas.get(antigo.referencia());
            if (avaliacao == null || metaId == null) {
                ignorados++;
                continue;
            }
            inserir("INSERT INTO progresso_meta (meta_id, avaliacao_id, percentual, registrado_em)"
                    + " VALUES (?, ?, ?, ?)",
                    metaId, avaliacao.id(), Double.parseDouble(detalhe.group(2)), avaliacao.data().atStartOfDay());
        }
        return ignorados;
    }

    private List<Linha> ler(String tipo) {
        return jdbc.query("SELECT r.id, r.nome, r.estado, r.detalhe, r.valor, r.referencia,"
                + " (SELECT c.conteudo FROM registro_campos c WHERE c.registro_id = r.id AND c.campo = 'data') AS data"
                + " FROM registro r WHERE r.tipo = ? ORDER BY r.id",
                (rs, n) -> new Linha(rs.getLong("id"), rs.getString("nome"), rs.getString("estado"),
                        rs.getString("detalhe"), rs.getDouble("valor"), rs.getObject("referencia", Long.class),
                        rs.getString("data")),
                tipo);
    }

    private static LocalDate data(String texto) {
        try {
            return LocalDate.parse(String.valueOf(texto));
        } catch (DateTimeException e) {
            return LocalDate.now();
        }
    }

    private Long inserir(String sql, Object... valores) {
        GeneratedKeyHolder chave = new GeneratedKeyHolder();
        jdbc.update(conexao -> {
            var comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < valores.length; i++) comando.setObject(i + 1, valores[i]);
            return comando;
        }, chave);
        return chave.getKeyAs(Long.class);
    }
}
