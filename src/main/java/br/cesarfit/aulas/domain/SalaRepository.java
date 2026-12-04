package br.cesarfit.aulas.domain;

import java.util.List;
import java.util.Optional;

public interface SalaRepository {
    Optional<Sala> porId(Long id);
    List<Sala> todas();
    Sala salvar(Sala sala);
    void excluir(Long id);
}
