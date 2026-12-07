package br.cesarfit.treino.infrastructure.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoDeFichaJpaRepository extends JpaRepository<SolicitacaoDeFichaJpa, Long> {
    List<SolicitacaoDeFichaJpa> findByAlunoIdOrderByIdDesc(Long alunoId);

    List<SolicitacaoDeFichaJpa> findAllByOrderByIdDesc();

    boolean existsByInstrutor_Id(Long instrutorId);
}
