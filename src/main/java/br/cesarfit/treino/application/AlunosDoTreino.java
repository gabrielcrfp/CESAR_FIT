package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.Nivel;
import java.util.Optional;

/** Porta para o contexto de Matrículas: só o que o Treino precisa saber do aluno. */
public interface AlunosDoTreino {
    record Aluno(Long id, Nivel nivel, boolean ativo) {}

    Optional<Aluno> porId(Long id);
}
