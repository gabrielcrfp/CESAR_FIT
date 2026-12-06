package br.cesarfit;

import br.cesarfit.treino.application.InstrutorComando;
import br.cesarfit.treino.application.SalvarInstrutor;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Dados para demonstração: um professor e um aluno matriculado, para entrar nos três perfis sem cadastrar nada.
 * Roda uma única vez (marcada em `cargas_iniciais`) e passa pelas mesmas regras das telas.
 * Professor: CREF 123456-G/PE · Aluno: CPF 529.982.247-25.
 */
@Component
class DadosDeDemonstracao {
    private static final Logger log = LoggerFactory.getLogger(DadosDeDemonstracao.class);
    private static final String CARGA = "dados-demonstracao-v1";
    static final String CREF = "123456-G/PE";
    static final String CPF = "52998224725";

    private final JdbcTemplate jdbc;
    private final Operacoes operacoes;
    private final Repositorio repositorio;
    private final SalvarInstrutor salvarInstrutor;
    private final boolean ativo;

    DadosDeDemonstracao(JdbcTemplate jdbc, Operacoes operacoes, Repositorio repositorio, SalvarInstrutor salvarInstrutor,
            @Value("${cesarfit.dados-demonstracao:true}") boolean ativo) {
        this.jdbc = jdbc;
        this.operacoes = operacoes;
        this.repositorio = repositorio;
        this.salvarInstrutor = salvarInstrutor;
        this.ativo = ativo;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void aoIniciar() {
        if (ativo) carregar();
    }

    void carregar() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS cargas_iniciais (codigo VARCHAR(80) PRIMARY KEY)");
        Integer aplicada = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cargas_iniciais WHERE codigo = ?", Integer.class, CARGA);
        if (aplicada != null && aplicada > 0) return;
        jdbc.update("INSERT INTO cargas_iniciais (codigo) VALUES (?)", CARGA);
        // Se o CREF ou o CPF já existirem, aquele cadastro é mantido como está.
        tentar("professor", () -> salvarInstrutor.executar(null,
                new InstrutorComando("Carla Mendes", CREF, "Musculação e hipertrofia", "(81) 98888-1234", "ATIVO")));
        tentar("aluno", () -> {
            Long planoId = repositorio.findByTipoOrderByIdAsc("plano").stream()
                    .filter(p -> "Completo".equalsIgnoreCase(p.nome.strip())).map(p -> p.id).findFirst().orElse(null);
            operacoes.cadastrarAluno(null, "João Silva", Map.of(
                    "cpf", CPF, "nascimento", "2000-05-10", "email", "joao.silva@email.com",
                    "telefone", "(81) 99999-0000", "situacao", "ATIVO"), planoId);
        });
    }

    private static void tentar(String oque, Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException e) {
            log.info("Dados de demonstração: {} não criado ({})", oque, e.getMessage());
        }
    }
}
