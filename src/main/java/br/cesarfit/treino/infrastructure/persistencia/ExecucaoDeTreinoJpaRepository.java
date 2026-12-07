package br.cesarfit.treino.infrastructure.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecucaoDeTreinoJpaRepository extends JpaRepository<ExecucaoDeTreinoJpa, Long> {
    List<ExecucaoDeTreinoJpa> findByAlunoIdOrderByDataDescIdDesc(Long alunoId);

    boolean existsByFicha_Id(Long fichaId);
}
