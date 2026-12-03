package br.cesarfit.financeiro.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDespesas extends JpaRepository<DespesaJpaEntity, Long> {
}
