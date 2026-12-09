package br.cesarfit.treino.infrastructure.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Linha de `carga_realizada`: exercício feito no treino e a carga usada. */
@Embeddable
public class CargaRealizadaJpa {
    @Column(name = "exercicio_id", nullable = false)
    Long exercicioId;

    Double carga;

    protected CargaRealizadaJpa() {}

    CargaRealizadaJpa(Long exercicioId, Double carga) {
        this.exercicioId = exercicioId;
        this.carga = carga;
    }
}
