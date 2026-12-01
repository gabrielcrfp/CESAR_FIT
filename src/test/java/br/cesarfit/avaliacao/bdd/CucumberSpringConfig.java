package br.cesarfit.avaliacao.bdd;

import io.cucumber.java.Before;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfig {
    @Autowired
    private JdbcTemplate jdbc;

    /** Estado limpo a cada cenário, no H2 em memória. */
    @Before
    public void limparBanco() {
        JdbcTestUtils.deleteFromTables(jdbc, "progresso_meta", "meta_avaliacao", "feedback", "avaliacao",
                "registro_campos", "registro");
    }
}
