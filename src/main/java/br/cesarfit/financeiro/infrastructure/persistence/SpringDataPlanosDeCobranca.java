package br.cesarfit.financeiro.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPlanosDeCobranca extends JpaRepository<PlanoDeCobrancaJpaEntity, Long> {
}
