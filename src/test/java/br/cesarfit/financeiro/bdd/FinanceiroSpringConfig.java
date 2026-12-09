package br.cesarfit.financeiro.bdd;

import io.cucumber.java.Before;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

@CucumberContextConfiguration
@SpringBootTest
public class FinanceiroSpringConfig {
    @Autowired
    private JdbcTemplate jdbc;

    /** Estado limpo a cada cenário, no H2 em memória. */
    @Before
    public void limparBanco() {
        JdbcTestUtils.deleteFromTables(jdbc, "fin_pagamento_mensalidade", "fin_mensalidade", "fin_cupom",
                "fin_despesa", "fin_despesa_recorrente", "fin_geracao_mensalidades", "fin_troca_plano", "fin_plano_cobranca", "registro_campos", "registro");
    }
}
