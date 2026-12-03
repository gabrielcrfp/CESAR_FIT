package br.cesarfit.financeiro.domain;

import java.util.List;
import java.util.Optional;

public interface DespesaRecorrenteRepository {
    DespesaRecorrente salvar(DespesaRecorrente recorrente);

    Optional<DespesaRecorrente> porId(Long id);

    List<DespesaRecorrente> todas();
}
