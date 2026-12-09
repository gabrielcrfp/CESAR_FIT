package br.cesarfit.aulas.domain;

import java.util.List;
import java.util.Optional;

public interface ModalidadeRepository {
    Optional<Modalidade> porId(Long id);
    List<Modalidade> todas();
    Modalidade salvar(Modalidade modalidade);
    void excluir(Long id);
}
