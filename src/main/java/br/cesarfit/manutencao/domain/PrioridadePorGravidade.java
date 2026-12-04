package br.cesarfit.manutencao.domain;

/** Estratégia padrão: a prioridade acompanha a gravidade do defeito. */
public class PrioridadePorGravidade implements RegraDePrioridade {
    @Override
    public Prioridade definir(Defeito defeito) {
        return switch (defeito.gravidade()) {
            case ALTA -> Prioridade.ALTA;
            case MEDIA -> Prioridade.MEDIA;
            case BAIXA -> Prioridade.BAIXA;
        };
    }
}
