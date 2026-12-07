package br.cesarfit.treino.infrastructure.acl;

import br.cesarfit.VinculosDeEquipamento;
import br.cesarfit.treino.infrastructure.persistencia.ExercicioJpaRepository;
import org.springframework.stereotype.Component;

/** Informa ao contexto de Manutenção que um equipamento ligado a um exercício não pode ser excluído. */
@Component
public class ExerciciosDoEquipamentoNoTreino implements VinculosDeEquipamento {
    private final ExercicioJpaRepository exercicios;

    public ExerciciosDoEquipamentoNoTreino(ExercicioJpaRepository exercicios) {
        this.exercicios = exercicios;
    }

    @Override
    public boolean existemPara(Long equipamentoId) {
        return exercicios.existsByEquipamentoId(equipamentoId);
    }
}
