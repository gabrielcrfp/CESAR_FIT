package br.cesarfit.treino.domain;

import java.util.Locale;

/** Registro profissional do instrutor no formato 000000-G/UF (G graduado, P provisionado). */
public record Cref(String valor) {
    public Cref {
        valor = Texto.limpo(valor).toUpperCase(Locale.ROOT);
        if (!valor.matches("[0-9]{6}-[GP]/[A-Z]{2}")) {
            throw new RegraDeTreinoViolada("Informe o CREF no formato 000000-G/UF");
        }
    }
}
