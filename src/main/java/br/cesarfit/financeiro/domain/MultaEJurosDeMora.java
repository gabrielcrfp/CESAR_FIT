package br.cesarfit.financeiro.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Estratégia padrão (limites do Código de Defesa do Consumidor):
 * multa de 2% e juros de 1% ao mês, proporcionais aos dias de atraso (mês comercial de 30 dias).
 */
public class MultaEJurosDeMora implements PoliticaDeEncargos {
    public static final BigDecimal MULTA_PERCENTUAL = new BigDecimal("2");
    public static final BigDecimal JUROS_PERCENTUAL_AO_MES = new BigDecimal("1");

    @Override
    public Dinheiro multa(Dinheiro principal) {
        return principal.percentual(MULTA_PERCENTUAL);
    }

    @Override
    public Dinheiro juros(Dinheiro principal, long dias) {
        if (dias <= 0) return Dinheiro.ZERO;
        BigDecimal percentual = JUROS_PERCENTUAL_AO_MES.multiply(BigDecimal.valueOf(dias))
                .divide(BigDecimal.valueOf(30), 6, RoundingMode.HALF_UP);
        return principal.percentual(percentual);
    }
}
