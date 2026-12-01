package br.cesarfit.avaliacao.infrastructure.persistence;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.Feedback;
import br.cesarfit.avaliacao.domain.Medida;
import br.cesarfit.avaliacao.domain.Valor;
import java.util.List;

final class AvaliacaoMapper {
    private AvaliacaoMapper() {
    }

    static Avaliacao paraDominio(AvaliacaoJpaEntity entidade) {
        return Avaliacao.reconstituir(entidade.id, entidade.alunoId,
                new Medida(entidade.medida.nome, entidade.medida.unidade), new Valor(entidade.valor),
                entidade.registradaEm,
                entidade.feedbacks.stream().map(f -> new Feedback(f.id, f.texto)).toList());
    }

    /** Copia o estado do agregado; feedbacks só são acrescentados, nunca alterados. */
    static void copiar(Avaliacao avaliacao, AvaliacaoJpaEntity entidade) {
        entidade.alunoId = avaliacao.alunoId();
        entidade.medida = new MedidaEmbeddable(avaliacao.medida().nome(), avaliacao.medida().unidade());
        entidade.valor = avaliacao.valor().quantia();
        entidade.registradaEm = avaliacao.registradaEm();
        avaliacao.feedbacks().stream().filter(f -> f.id() == null).forEach(f -> {
            FeedbackJpaEntity novo = new FeedbackJpaEntity();
            novo.texto = f.texto();
            entidade.feedbacks.add(novo);
        });
    }

    /** Devolve ao agregado os IDs gerados pelo banco. */
    static void copiarIds(AvaliacaoJpaEntity entidade, Avaliacao avaliacao) {
        avaliacao.identificar(entidade.id);
        List<Feedback> feedbacks = avaliacao.feedbacks();
        for (int i = 0; i < feedbacks.size(); i++) feedbacks.get(i).identificar(entidade.feedbacks.get(i).id);
    }
}
