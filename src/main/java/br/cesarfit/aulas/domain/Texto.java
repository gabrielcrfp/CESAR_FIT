package br.cesarfit.aulas.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

/** Utilitários de texto do domínio: comparação sem acentos, maiúsculas ou espaços nas pontas. */
public final class Texto {
    private Texto() {}

    public static String normalizar(String texto) {
        return Normalizer.normalize(Objects.toString(texto, ""), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public static String limpo(String texto) {
        return Objects.toString(texto, "").strip();
    }

    public static boolean vazio(String texto) {
        return limpo(texto).isEmpty();
    }

    public static boolean iguais(String a, String b) {
        return normalizar(a).equals(normalizar(b));
    }
}
