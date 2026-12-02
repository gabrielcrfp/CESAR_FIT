package br.cesarfit.treino.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

/** Utilitários de texto do domínio: comparação sem acentos, maiúsculas ou espaços nas pontas. */
final class Texto {
    private Texto() {}

    static String normalizar(String texto) {
        return Normalizer.normalize(Objects.toString(texto, ""), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase(Locale.ROOT);
    }

    static String limpo(String texto) {
        return Objects.toString(texto, "").strip();
    }

    static boolean vazio(String texto) {
        return limpo(texto).isEmpty();
    }
}
