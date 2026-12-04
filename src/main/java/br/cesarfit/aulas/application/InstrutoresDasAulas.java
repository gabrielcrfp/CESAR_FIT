package br.cesarfit.aulas.application;

import java.util.List;
import java.util.Optional;

/** Porta para o contexto de Treino, onde os instrutores são cadastrados. */
public interface InstrutoresDasAulas {
    record Instrutor(Long id, String nome, boolean ativo, String especialidade) {}

    Optional<Instrutor> porId(Long id);

    List<Instrutor> todos();
}
