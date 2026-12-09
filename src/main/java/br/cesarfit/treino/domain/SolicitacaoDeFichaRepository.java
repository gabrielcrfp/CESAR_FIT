package br.cesarfit.treino.domain;

import java.util.List;
import java.util.Optional;

public interface SolicitacaoDeFichaRepository {
    Optional<SolicitacaoDeFicha> porId(Long id);

    /** Da mais recente para a mais antiga. */
    List<SolicitacaoDeFicha> doAluno(Long alunoId);

    /** Da mais recente para a mais antiga. */
    List<SolicitacaoDeFicha> todas();

    boolean existemParaInstrutor(Long instrutorId);

    SolicitacaoDeFicha salvar(SolicitacaoDeFicha solicitacao);
}
