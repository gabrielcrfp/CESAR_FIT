package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.Divisao;
import jakarta.persistence.*;

/** Linha de `exercicio_solicitado`: exercício escolhido pelo aluno e a divisão. */
@Embeddable
public class ExercicioSolicitadoJpa {
    @Column(name = "exercicio_id", nullable = false)
    Long exercicioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    Divisao divisao;

    protected ExercicioSolicitadoJpa() {}

    ExercicioSolicitadoJpa(Long exercicioId, Divisao divisao) {
        this.exercicioId = exercicioId;
        this.divisao = divisao;
    }
}
