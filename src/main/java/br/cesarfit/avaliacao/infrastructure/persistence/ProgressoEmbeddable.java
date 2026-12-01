package br.cesarfit.avaliacao.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ProgressoEmbeddable {
    @Column(name = "percentual", nullable = false)
    double percentual;

    protected ProgressoEmbeddable() {
    }

    ProgressoEmbeddable(double percentual) {
        this.percentual = percentual;
    }
}
