package br.cesarfit.financeiro.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataMensalidades extends JpaRepository<MensalidadeJpaEntity, Long> {
    boolean existsByMatriculaIdAndCompetencia(Long matriculaId, String competencia);

    List<MensalidadeJpaEntity> findByAlunoId(Long alunoId);

    boolean existsByAlunoId(Long alunoId);
}
