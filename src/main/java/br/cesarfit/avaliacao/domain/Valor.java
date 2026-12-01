package br.cesarfit.avaliacao.domain;

/** Resultado numérico de uma avaliação: finito e maior ou igual a zero. */
public record Valor(double quantia) {
    public Valor {
        if (!Double.isFinite(quantia) || quantia < 0) throw new ErroDeNegocio("Dados inválidos");
    }
}
