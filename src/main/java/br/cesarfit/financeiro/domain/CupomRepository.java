package br.cesarfit.financeiro.domain;

import java.util.List;
import java.util.Optional;

public interface CupomRepository {
    Cupom salvar(Cupom cupom);

    Optional<Cupom> porId(Long id);

    Optional<Cupom> porCodigo(String codigo);

    List<Cupom> todos();

    void excluir(Long id);
}
