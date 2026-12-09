package br.cesarfit.treino.domain;

import java.util.List;
import java.util.Optional;

public interface ExecucaoDeTreinoRepository {
    Optional<ExecucaoDeTreino> porId(Long id);

    /** Do mais recente para o mais antigo. */
    List<ExecucaoDeTreino> doAluno(Long alunoId);

    boolean existemParaFicha(Long fichaId);

    ExecucaoDeTreino salvar(ExecucaoDeTreino execucao);

    void excluir(Long id);
}
