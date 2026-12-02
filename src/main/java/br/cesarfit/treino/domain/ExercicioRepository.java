package br.cesarfit.treino.domain;

import java.util.List;
import java.util.Optional;

public interface ExercicioRepository {
    Optional<Exercicio> porId(Long id);
    List<Exercicio> todos();
    Exercicio salvar(Exercicio exercicio);
    void excluir(Long id);
}
