package br.cesarfit.financeiro.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

/** Objeto de valor: quantia em reais, sempre com 2 casas decimais (nada de double para dinheiro). */
public final class Dinheiro implements Comparable<Dinheiro> {
    public static final Dinheiro ZERO = new Dinheiro(BigDecimal.ZERO);
    private static final NumberFormat REAIS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private final BigDecimal valor;

    private Dinheiro(BigDecimal valor) {
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    public static Dinheiro de(BigDecimal valor) {
        if (valor == null) throw new ErroFinanceiro("Informe o valor");
        return new Dinheiro(valor);
    }

    public static Dinheiro de(String valor) {
        if (valor == null || valor.isBlank()) throw new ErroFinanceiro("Informe o valor");
        String limpo = valor.replace("R$", "").replace(" ", "").trim();
        if (limpo.contains(",")) limpo = limpo.replace(".", "").replace(",", ".");
        try {
            return new Dinheiro(new BigDecimal(limpo));
        } catch (NumberFormatException e) {
            throw new ErroFinanceiro("Valor inválido: " + valor);
        }
    }

    public Dinheiro mais(Dinheiro outro) {
        return new Dinheiro(valor.add(outro.valor));
    }

    public Dinheiro menos(Dinheiro outro) {
        return new Dinheiro(valor.subtract(outro.valor));
    }

    /** Percentual (ex.: 2 = 2%). */
    public Dinheiro percentual(BigDecimal percentual) {
        return new Dinheiro(valor.multiply(percentual).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    }

    public Dinheiro menor(Dinheiro outro) {
        return compareTo(outro) <= 0 ? this : outro;
    }

    public boolean positivo() {
        return valor.signum() > 0;
    }

    public boolean zero() {
        return valor.signum() == 0;
    }

    public boolean maiorQue(Dinheiro outro) {
        return compareTo(outro) > 0;
    }

    public BigDecimal valor() {
        return valor;
    }

    @Override
    public int compareTo(Dinheiro outro) {
        return valor.compareTo(outro.valor);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Dinheiro d && valor.compareTo(d.valor) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return REAIS.format(valor).replace(' ', ' ');
    }
}
