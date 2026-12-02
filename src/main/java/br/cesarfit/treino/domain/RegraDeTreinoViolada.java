package br.cesarfit.treino.domain;

/** Violação de uma regra de negócio do contexto de Treino. */
public class RegraDeTreinoViolada extends IllegalArgumentException {
    public RegraDeTreinoViolada(String mensagem) {
        super(mensagem);
    }
}
