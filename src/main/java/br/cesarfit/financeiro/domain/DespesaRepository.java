package br.cesarfit.financeiro.domain;

import java.util.List;
import java.util.Optional;

public interface DespesaRepository {
    Despesa salvar(Despesa despesa);

    Optional<Despesa> porId(Long id);

    List<Despesa> todas();

    void excluir(Long id);
}
