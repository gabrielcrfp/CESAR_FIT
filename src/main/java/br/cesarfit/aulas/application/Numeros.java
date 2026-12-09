package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.RegraDeAulaViolada;

/** Converte os números digitados na tela, com mensagens de negócio. */
final class Numeros {
    private Numeros() {}

    static Integer inteiroOpcional(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) return null;
        return inteiro(texto, mensagem);
    }

    static int inteiro(String texto, String mensagem) {
        try {
            double valor = Double.parseDouble(texto.trim().replace(',', '.'));
            if (valor != Math.floor(valor) || Double.isInfinite(valor)) throw new RegraDeAulaViolada(mensagem);
            return Math.toIntExact((long) valor);
        } catch (NumberFormatException | ArithmeticException | NullPointerException e) {
            throw new RegraDeAulaViolada(mensagem);
        }
    }
}
