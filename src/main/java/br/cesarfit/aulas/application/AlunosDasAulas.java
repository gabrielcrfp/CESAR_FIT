package br.cesarfit.aulas.application;

import java.util.Optional;

/** Porta para o contexto de Matrículas: só o que Aulas precisa saber do aluno. */
public interface AlunosDasAulas {
    /**
     * @param matriculaVigente tem matrícula ativa dentro da vigência
     * @param plano nome do plano da matrícula vigente (ou null)
     * @param planoIncluiAulas o plano da matrícula vigente dá direito a aulas coletivas
     */
    record Aluno(Long id, String nome, boolean ativo, boolean matriculaVigente, String plano, boolean planoIncluiAulas) {}

    Optional<Aluno> porId(Long id);
}
