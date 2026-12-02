package br.cesarfit.financeiro.domain;

import java.util.Optional;

/** Porta de persistência do plano de cobrança por matrícula. */
public interface PlanoDeCobrancaRepository {
    PlanoDeCobranca salvar(PlanoDeCobranca plano);

    Optional<PlanoDeCobranca> daMatricula(Long matriculaId);
}
