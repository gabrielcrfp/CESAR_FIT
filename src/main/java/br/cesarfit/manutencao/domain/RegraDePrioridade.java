package br.cesarfit.manutencao.domain;

/** Padrão Strategy: como a prioridade da ordem é definida. */
public interface RegraDePrioridade {
    Prioridade definir(Defeito defeito);
}
