package br.cesarfit.manutencao.application;

import java.util.function.Supplier;

/** Porta: roda o caso de uso numa transação. */
public interface Transacao {
    <T> T executar(Supplier<T> acao);
}
