package br.cesarfit.aulas.bdd;

import br.cesarfit.aulas.application.Relogio;
import io.cucumber.java.Before;
import io.cucumber.spring.CucumberContextConfiguration;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

@CucumberContextConfiguration
@SpringBootTest
@Import(AulasSpringConfig.RelogioDosCenarios.class)
public class AulasSpringConfig {
    @Autowired
    private JdbcTemplate jdbc;

    /** Estado limpo a cada cenário, no H2 em memória (instrutores ficam na tabela própria do Treino). */
    @Before
    public void limparBanco() {
        JdbcTestUtils.deleteFromTables(jdbc, "carga_realizada", "execucao_treino", "exercicio_solicitado", "solicitacao_ficha", "item_prescrito", "ficha", "instrutor", "registro_campos", "registro");
    }

    /** Relógio controlado pelos cenários ("Dado que agora é ..."), no lugar do relógio do sistema. */
    public static class RelogioFixo implements Relogio {
        private LocalDateTime agora = LocalDateTime.of(2026, 11, 10, 9, 0);

        @Override
        public LocalDateTime agora() {
            return agora;
        }

        public void ajustar(LocalDateTime agora) {
            this.agora = agora;
        }
    }

    @TestConfiguration
    static class RelogioDosCenarios {
        @Bean
        @Primary
        RelogioFixo relogioFixo() {
            return new RelogioFixo();
        }
    }
}
