package br.cesarfit.financeiro.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDespesasRecorrentes extends JpaRepository<DespesaRecorrenteJpaEntity, Long> {
}
