package br.cesarfit.treino.domain;

import java.util.Locale;

/** Por quanto tempo a ficha vale. */
public enum Duracao {
    QUATRO_SEMANAS("4", 4), SEIS_SEMANAS("6", 6), OITO_SEMANAS("8", 8), DOZE_SEMANAS("12", 12),
    DEZESSEIS_SEMANAS("16", 16), VINTE_QUATRO_SEMANAS("24", 24),
    /** Data final escolhida pelo instrutor. */
    PERSONALIZADA("PERSONALIZADA", 0),
    /** Sem vencimento: vale até ser substituída. */
    INDETERMINADA("INDETERMINADA", 0);

    private final String codigo;
    private final int semanas;

    Duracao(String codigo, int semanas) {
        this.codigo = codigo;
        this.semanas = semanas;
    }

    public String codigo() {
        return codigo;
    }

    public int semanas() {
        return semanas;
    }

    public static Duracao de(String codigo) {
        String valor = Texto.limpo(codigo).toUpperCase(Locale.ROOT);
        if (valor.isEmpty()) return PERSONALIZADA;
        for (Duracao duracao : values()) {
            if (duracao.codigo.equals(valor)) return duracao;
        }
        throw new RegraDeTreinoViolada("Selecione a duração da ficha");
    }
}
