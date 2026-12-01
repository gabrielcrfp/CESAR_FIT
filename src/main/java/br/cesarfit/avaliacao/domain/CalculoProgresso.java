package br.cesarfit.avaliacao.domain;

/** Strategy: regra de cálculo do progresso de uma meta. */
public interface CalculoProgresso {
    double calcular(double inicial, double alvo, double atual);
}
