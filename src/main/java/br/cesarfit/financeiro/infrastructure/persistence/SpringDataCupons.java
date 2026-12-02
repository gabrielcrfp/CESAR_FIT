package br.cesarfit.financeiro.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCupons extends JpaRepository<CupomJpaEntity, Long> {
    Optional<CupomJpaEntity> findByCodigo(String codigo);
}
