package br.cesarfit.avaliacao.domain;

import java.util.List;
import java.util.Optional;

/** Porta de persistência do agregado Avaliação. */
public interface AvaliacaoRepository {
    Avaliacao salvar(Avaliacao avaliacao);
    Optional<Avaliacao> porId(Long id);
    /** Ordenadas por medida e data. */
    List<Avaliacao> porAluno(Long alunoId);
    boolean existeDoAluno(Long alunoId);
}
