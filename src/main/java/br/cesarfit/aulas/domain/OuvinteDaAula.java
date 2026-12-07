package br.cesarfit.aulas.domain;

/**
 * Padrão Observer: quem precisa reagir ao que acontece com uma aula se registra como ouvinte.
 * Os casos de uso avisam os ouvintes depois de mudar a aula, na mesma transação.
 */
public interface OuvinteDaAula {
    default void aulaCancelada(Aula aula) {}

    default void chamadaFechada(Aula aula) {}
}
