package br.cesarfit.avaliacao.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataAvaliacaoRepository extends JpaRepository<AvaliacaoJpaEntity, Long> {
    @Query("select a from AvaliacaoJpaEntity a where a.alunoId = :alunoId"
            + " order by lower(a.medida.nome), a.registradaEm, a.id")
    List<AvaliacaoJpaEntity> listarDoAluno(@Param("alunoId") Long alunoId);

    boolean existsByAlunoId(Long alunoId);
}
