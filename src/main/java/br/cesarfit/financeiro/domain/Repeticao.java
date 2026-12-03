package br.cesarfit.financeiro.domain;

/**
 * Como uma despesa se repete: não repete, todo mês sem prazo ou por um número de meses (parcelas).
 * Com valor variável (água, luz) o sistema não lança sozinho: espera o valor da conta.
 */
public record Repeticao(Tipo tipo, Integer meses, boolean valorVariavel) {
    public static final int MESES_MAXIMOS = 60;

    public enum Tipo { NAO, MENSAL, PARCELAS }

    public static final Repeticao NENHUMA = new Repeticao(Tipo.NAO, null, false);

    public Repeticao {
        if (tipo == null) tipo = Tipo.NAO;
        if (tipo == Tipo.PARCELAS && (meses == null || meses < 2 || meses > MESES_MAXIMOS)) {
            throw new ErroFinanceiro("Informe de 2 a " + MESES_MAXIMOS + " meses para repetir a despesa");
        }
        if (tipo != Tipo.PARCELAS) meses = null;
        if (tipo == Tipo.NAO) valorVariavel = false;
    }

    public boolean repete() {
        return tipo != Tipo.NAO;
    }
}
