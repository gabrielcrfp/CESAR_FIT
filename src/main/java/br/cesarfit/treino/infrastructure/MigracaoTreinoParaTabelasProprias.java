package br.cesarfit.treino.infrastructure;

import br.cesarfit.Repositorio;
import br.cesarfit.treino.domain.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Copia, uma única vez, instrutores, exercícios e fichas da tabela genérica `registro` para as tabelas
 * próprias do Treino (`instrutor`, `exercicio`, `ficha`, `item_prescrito`), mantendo os mesmos ids para
 * que as referências continuem válidas. Depois remove as linhas antigas.
 * Roda depois dos ajustes de PlanosIniciais, que ainda tratam fichas no formato antigo.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class MigracaoTreinoParaTabelasProprias implements CommandLineRunner {
    private static final Logger LOG = LoggerFactory.getLogger(MigracaoTreinoParaTabelasProprias.class);
    private static final String CARGA = "treino-tabelas-proprias-v1";
    private static final List<String> TIPOS_ANTIGOS = List.of("ficha", "exercicio", "instrutor", "execucao");

    private final JdbcTemplate jdbc;
    private final Repositorio repositorio;
    private final TransactionTemplate transacao;

    public MigracaoTreinoParaTabelasProprias(JdbcTemplate jdbc, Repositorio repositorio,
            PlatformTransactionManager gerenciador) {
        this.jdbc = jdbc;
        this.repositorio = repositorio;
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

        Set<Long> instrutores = new HashSet<>();
        for (Instrutor i : new LegadoRegistroInstrutorRepository(repositorio).todos()) {
            jdbc.update("INSERT INTO instrutor (id, nome, cref, especialidade, telefone, ativo) VALUES (?, ?, ?, ?, ?, ?)",
                    i.id(), texto(i.nome(), "Instrutor " + i.id()), i.cref() == null ? null : i.cref().valor(),
                    i.especialidade(), i.telefone(), i.ativo());
            instrutores.add(i.id());
        }

        Set<Long> exercicios = new HashSet<>();
        for (Exercicio e : new LegadoRegistroExercicioRepository(repositorio).todos()) {
            jdbc.update("INSERT INTO exercicio (id, nome, grupo_muscular, equipamento_id, detalhes) VALUES (?, ?, ?, ?, ?)",
                    e.id(), texto(e.nome(), "Exercício " + e.id()), e.grupo() == null ? null : e.grupo().name(),
                    e.equipamentoId(), e.detalhes());
            exercicios.add(e.id());
        }

        int fichas = 0;
        for (Ficha f : new LegadoRegistroFichaRepository(repositorio).todas()) {
            if (f.alunoId() == null) {
                LOG.warn("Ficha {} sem aluno não foi migrada", f.id());
                continue;
            }
            Vigencia v = f.vigencia();
            jdbc.update("INSERT INTO ficha (id, aluno_id, titulo, instrutor_id, objetivo, observacoes, inicio, duracao,"
                    + " validade, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    f.id(), f.alunoId(), texto(f.titulo(), "Ficha " + f.id()),
                    instrutores.contains(f.instrutorId()) ? f.instrutorId() : null,
                    f.objetivo() == null ? null : f.objetivo().name(), f.observacoes(),
                    v == null ? null : v.inicio(), v == null ? null : v.duracao().name(),
                    v == null ? null : v.validade(), f.estado().name());
            int ordem = 0;
            for (ItemPrescrito item : f.itens()) {
                if (!exercicios.contains(item.exercicioId())) {
                    LOG.warn("Item da ficha {} aponta para o exercício {} inexistente; ignorado", f.id(), item.exercicioId());
                    continue;
                }
                jdbc.update("INSERT INTO item_prescrito (ficha_id, exercicio_id, ordem, divisao, series, repeticoes,"
                        + " descanso_segundos, carga, observacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        f.id(), item.exercicioId(), ordem++, item.divisao().name(), item.series(),
                        item.repeticoes() == null ? null : item.repeticoes().toString(), item.descansoSegundos(),
                        item.carga(), item.observacao());
            }
            fichas++;
        }

        String tipos = "'" + String.join("','", TIPOS_ANTIGOS) + "'";
        jdbc.update("DELETE FROM registro_campos WHERE registro_id IN (SELECT id FROM registro WHERE tipo IN (" + tipos + "))");
        jdbc.update("DELETE FROM registro WHERE tipo IN (" + tipos + ")");
        // Por último: no H2, o ALTER TABLE confirma a transação.
        for (String tabela : List.of("instrutor", "exercicio", "ficha")) {
            Long proximo = jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) + 1 FROM " + tabela, Long.class);
            jdbc.execute("ALTER TABLE " + tabela + " ALTER COLUMN id RESTART WITH " + proximo);
        }
        if (!instrutores.isEmpty() || !exercicios.isEmpty() || fichas > 0) {
            LOG.info("Treino migrado para tabelas próprias: {} instrutor(es), {} exercício(s), {} ficha(s)",
                    instrutores.size(), exercicios.size(), fichas);
        }
    }

    private static String texto(String valor, String padrao) {
        return valor == null || valor.isBlank() ? padrao : valor;
    }
}
