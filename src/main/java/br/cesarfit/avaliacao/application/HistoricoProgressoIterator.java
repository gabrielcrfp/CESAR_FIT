package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.Meta;
import br.cesarfit.avaliacao.domain.ProgressoMeta;
import java.util.Comparator;
import java.util.Iterator;

/** Iterator: percorre o histórico de uma meta em ordem cronológica, sem expor a lista interna. */
public class HistoricoProgressoIterator implements Iterator<ProgressoMeta> {
    private final Iterator<ProgressoMeta> ordenado;

    public HistoricoProgressoIterator(Meta meta) {
        this.ordenado = meta.historico().stream()
                .sorted(Comparator.comparing(ProgressoMeta::registradoEm))
                .iterator();
    }

    @Override
    public boolean hasNext() {
        return ordenado.hasNext();
    }

    @Override
    public ProgressoMeta next() {
        return ordenado.next();
    }
}
