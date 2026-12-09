package br.cesarfit.financeiro.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataGeracoesDeMensalidades extends JpaRepository<GeracaoDeMensalidadesJpaEntity, Long> {
    Optional<GeracaoDeMensalidadesJpaEntity> findFirstByOrderByQuandoDescIdDesc();
}
