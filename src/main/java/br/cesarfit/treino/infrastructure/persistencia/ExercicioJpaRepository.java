package br.cesarfit.treino.infrastructure.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExercicioJpaRepository extends JpaRepository<ExercicioJpa, Long> {
    List<ExercicioJpa> findAllByOrderByIdAsc();

    boolean existsByEquipamentoId(Long equipamentoId);
}
