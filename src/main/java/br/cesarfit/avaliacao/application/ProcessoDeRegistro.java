package br.cesarfit.avaliacao.application;

/**
 * Template Method: fluxo fixo de todo registro. As subclasses implementam só as etapas específicas.
 *
 * @param <C> comando de entrada
 * @param <R> resultado do caso de uso
 */
public abstract class ProcessoDeRegistro<C, R> {
    private final ExecutorTransacional transacao;

    protected ProcessoDeRegistro(ExecutorTransacional transacao) {
        this.transacao = transacao;
    }

    public final R executar(C comando) {
        return transacao.executar(() -> {
            validar(comando);
            Object contexto = carregar(comando);
            R resultado = aplicarRegra(contexto, comando);
            persistir(resultado);
            publicarEventos(resultado);
            return resultado;
        });
    }

    protected abstract void validar(C comando);

    protected abstract Object carregar(C comando);

    protected abstract R aplicarRegra(Object contexto, C comando);

    protected abstract void persistir(R resultado);

    protected void publicarEventos(R resultado) {
    }
}
