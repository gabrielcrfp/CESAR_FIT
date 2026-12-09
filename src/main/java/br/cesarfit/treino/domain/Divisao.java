package br.cesarfit.treino.domain;

import java.util.Locale;

/** Divisão do treino (Treino A, B, C…). */
public enum Divisao {
    A, B, C, D, E;

    public static Divisao de(String texto) {
        String valor = Texto.limpo(texto).toUpperCase(Locale.ROOT);
        if (valor.isEmpty()) return A;
        try {
            return valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw new RegraDeTreinoViolada("Divisão inválida: " + valor);
        }
    }
}
