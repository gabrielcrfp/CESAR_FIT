package br.cesarfit.treino.infrastructure;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

/** Leitura tolerante dos campos chave-valor do Registro (dados antigos podem estar incompletos). */
final class Campos {
    private Campos() {}

    static String texto(Map<String, String> campos, String chave) {
        return Objects.toString(campos.get(chave), "").trim();
    }

    static Long id(Map<String, String> campos, String chave) {
        try {
            return Long.valueOf(texto(campos, chave));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static int inteiro(Map<String, String> campos, String chave) {
        try {
            return Integer.parseInt(texto(campos, chave));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static Double decimal(Map<String, String> campos, String chave) {
        try {
            return Double.valueOf(texto(campos, chave));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static LocalDate data(Map<String, String> campos, String chave) {
        try {
            return LocalDate.parse(texto(campos, chave));
        } catch (RuntimeException e) {
            return null;
        }
    }

    static String nuloSeVazio(String texto) {
        return texto == null || texto.isBlank() ? null : texto;
    }

    static void definir(Map<String, String> campos, String chave, Object valor) {
        if (valor == null || valor.toString().isBlank()) campos.remove(chave);
        else campos.put(chave, valor.toString());
    }

    static String numero(Double valor) {
        if (valor == null) return null;
        return valor == Math.floor(valor) ? String.valueOf(valor.longValue()) : String.valueOf(valor);
    }
}
