package br.cesarfit.treino.domain;

import java.util.List;
import java.util.Optional;

public interface InstrutorRepository {
    Optional<Instrutor> porId(Long id);
    List<Instrutor> todos();
    Instrutor salvar(Instrutor instrutor);
    void excluir(Long id);
}
