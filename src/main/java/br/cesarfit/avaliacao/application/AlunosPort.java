package br.cesarfit.avaliacao.application;

/** Porta para o MatriculasContext (ACL): só confirma que o aluno existe e devolve o ID. */
public interface AlunosPort {
    Long confirmar(Long alunoId);
}
