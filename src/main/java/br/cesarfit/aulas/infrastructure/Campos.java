package br.cesarfit.aulas.infrastructure;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Objects;

/** Leitura tolerante dos campos chave-valor do Registro (aulas antigas podem ter campos faltando). */
final class Campos {
    private Campos() {}

    static String texto(Map<String, String> campos, String chave) {
        return Objects.toString(campos.get(chave), "").trim();
    }

    static String nuloSeVazio(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    static Long id(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : Long.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static Long id(Map<String, String> campos, String chave) {
        return id(texto(campos, chave));
    }

    static Integer inteiro(Map<String, String> campos, String chave) {
        try {
            return Integer.valueOf(texto(campos, chave));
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

    static LocalTime hora(Map<String, String> campos, String chave) {
        try {
            return LocalTime.parse(texto(campos, chave));
        } catch (RuntimeException e) {
            return null;
        }
    }

    static LocalDateTime instante(Map<String, String> campos, String chave) {
        try {
            return LocalDateTime.parse(texto(campos, chave));
        } catch (RuntimeException e) {
            return null;
        }
    }

    static void definir(Map<String, String> campos, String chave, Object valor) {
        if (valor == null || valor.toString().isBlank()) campos.remove(chave);
        else campos.put(chave, valor.toString());
    }
}
