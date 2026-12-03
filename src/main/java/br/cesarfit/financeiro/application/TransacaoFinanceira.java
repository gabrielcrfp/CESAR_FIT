package br.cesarfit.financeiro.application;

import java.util.function.Supplier;

/** Porta: abre uma transação por caso de uso (implementada na infraestrutura). */
public interface TransacaoFinanceira {
    <T> T executar(Supplier<T> acao);
}
