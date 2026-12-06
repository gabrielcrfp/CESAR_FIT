package br.cesarfit.treino.infrastructure.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FichaJpaRepository extends JpaRepository<FichaJpa, Long> {
    List<FichaJpa> findAllByOrderByIdAsc();

    List<FichaJpa> findByAlunoIdOrderByIdAsc(Long alunoId);

    boolean existsByAlunoId(Long alunoId);

    boolean existsByInstrutor_Id(Long instrutorId);

    @Query("select count(i) > 0 from ItemPrescritoJpa i where i.exercicio.id = :exercicioId")
    boolean algumItemComExercicio(@Param("exercicioId") Long exercicioId);
}
