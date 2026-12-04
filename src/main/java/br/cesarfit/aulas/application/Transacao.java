package br.cesarfit.aulas.application;

import java.util.function.Supplier;

/** Porta: executa um caso de uso dentro de uma transação. */
public interface Transacao {
    <T> T executar(Supplier<T> acao);
}
