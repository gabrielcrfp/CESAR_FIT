package br.cesarfit.avaliacao.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataMetaRepository extends JpaRepository<MetaJpaEntity, Long> {
    List<MetaJpaEntity> findByAlunoIdOrderByIdAsc(Long alunoId);

    boolean existsByAvaliacaoInicialId(Long avaliacaoId);

    @Query("select count(p) > 0 from ProgressoJpaEntity p where p.avaliacaoId = :avaliacaoId")
    boolean existeProgressoDaAvaliacao(@Param("avaliacaoId") Long avaliacaoId);
}
