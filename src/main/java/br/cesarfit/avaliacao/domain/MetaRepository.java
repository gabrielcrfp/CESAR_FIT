package br.cesarfit.avaliacao.domain;

import java.util.List;
import java.util.Optional;

/** Porta de persistência do agregado Meta. */
public interface MetaRepository {
    Meta salvar(Meta meta);
    Optional<Meta> porId(Long id);
    List<Meta> porAluno(Long alunoId);
    /** Consulta direta: a avaliação é base de meta ou aparece em algum progresso? */
    boolean usaAvaliacao(Long avaliacaoId);
}
