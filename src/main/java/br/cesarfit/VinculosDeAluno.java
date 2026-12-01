package br.cesarfit;

/** Permite a outros contextos impedir a exclusão de um aluno que ainda possui vínculos neles. */
public interface VinculosDeAluno {
    boolean existemPara(Long alunoId);
}
