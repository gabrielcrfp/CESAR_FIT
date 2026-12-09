package br.cesarfit.treino.domain;

import java.util.List;
import java.util.Optional;

public interface FichaRepository {
    Optional<Ficha> porId(Long id);
    List<Ficha> todas();
    List<Ficha> doAluno(Long alunoId);
    boolean algumaUsaExercicio(Long exercicioId);
    boolean algumaDoInstrutor(Long instrutorId);
    Ficha salvar(Ficha ficha);
    void excluir(Long id);
}
