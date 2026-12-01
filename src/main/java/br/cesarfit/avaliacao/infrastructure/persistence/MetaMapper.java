package br.cesarfit.avaliacao.infrastructure.persistence;

import br.cesarfit.avaliacao.domain.Medida;
import br.cesarfit.avaliacao.domain.Meta;
import br.cesarfit.avaliacao.domain.Progresso;
import br.cesarfit.avaliacao.domain.ProgressoMeta;
import java.util.List;

final class MetaMapper {
    private MetaMapper() {
    }

    static Meta paraDominio(MetaJpaEntity entidade) {
        return Meta.reconstituir(entidade.id, entidade.alunoId,
                new Medida(entidade.medida.nome, entidade.medida.unidade), entidade.valorInicial,
                entidade.valorAlvo, entidade.avaliacaoInicialId, entidade.estado,
                new Progresso(entidade.progresso.percentual),
                entidade.progressos.stream().map(p -> new ProgressoMeta(p.id, p.avaliacaoId,
                        new Progresso(p.progresso.percentual), p.registradoEm)).toList());
    }

    /** Copia o estado do agregado; o histórico só recebe novos registros. */
    static void copiar(Meta meta, MetaJpaEntity entidade) {
        entidade.alunoId = meta.alunoId();
        entidade.medida = new MedidaEmbeddable(meta.medida().nome(), meta.medida().unidade());
        entidade.valorInicial = meta.valorInicial();
        entidade.valorAlvo = meta.valorAlvo();
        entidade.avaliacaoInicialId = meta.avaliacaoInicialId();
        entidade.estado = meta.estado();
        entidade.progresso = new ProgressoEmbeddable(meta.progresso().percentual());
        meta.historico().stream().filter(p -> p.id() == null).forEach(p -> {
            ProgressoJpaEntity novo = new ProgressoJpaEntity();
            novo.avaliacaoId = p.avaliacaoId();
            novo.progresso = new ProgressoEmbeddable(p.progresso().percentual());
            novo.registradoEm = p.registradoEm();
            entidade.progressos.add(novo);
        });
    }

    /** Devolve ao agregado os IDs gerados pelo banco. */
    static void copiarIds(MetaJpaEntity entidade, Meta meta) {
        meta.identificar(entidade.id);
        List<ProgressoMeta> historico = meta.historico();
        for (int i = 0; i < historico.size(); i++) historico.get(i).identificar(entidade.progressos.get(i).id);
    }
}
