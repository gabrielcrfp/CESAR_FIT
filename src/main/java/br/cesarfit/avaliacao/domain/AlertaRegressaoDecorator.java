package br.cesarfit.avaliacao.domain;

import java.util.Optional;

/** Decorator: acrescenta o alerta de regressão à estratégia escolhida, sem mudar o cálculo. */
public class AlertaRegressaoDecorator implements CalculoProgresso {
    private final CalculoProgresso delegate;

    public AlertaRegressaoDecorator(CalculoProgresso delegate) {
        this.delegate = delegate;
    }

    @Override
    public double calcular(double inicial, double alvo, double atual) {
        return delegate.calcular(inicial, alvo, atual);
    }

    /** Usado pelo caso de uso ao comparar com o último progresso. */
    public Optional<String> alerta(Progresso ultimo, Progresso atual) {
        if (atual.percentual() >= ultimo.percentual()) return Optional.empty();
        return Optional.of("Alerta: o progresso caiu de %.0f%% para %.0f%%"
                .formatted(ultimo.percentual(), atual.percentual()));
    }
}
