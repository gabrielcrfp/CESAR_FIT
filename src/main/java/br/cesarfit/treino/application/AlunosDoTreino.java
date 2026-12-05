package br.cesarfit.treino.application;

import java.util.Optional;

/** Porta para o contexto de Matrículas: só o que o Treino precisa saber do aluno. */
public interface AlunosDoTreino {
    record Aluno(Long id, boolean ativo) {}

    Optional<Aluno> porId(Long id);
}
