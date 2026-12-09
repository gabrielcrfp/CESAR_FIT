package br.cesarfit.treino.infrastructure.acl;

import br.cesarfit.VinculosDeAluno;
import br.cesarfit.treino.infrastructure.persistencia.FichaJpaRepository;
import org.springframework.stereotype.Component;

/** Informa ao contexto de Matrículas que um aluno com fichas não pode ser excluído. */
@Component
public class FichasDoAlunoNoTreino implements VinculosDeAluno {
    private final FichaJpaRepository fichas;

    public FichasDoAlunoNoTreino(FichaJpaRepository fichas) {
        this.fichas = fichas;
    }

    @Override
    public boolean existemPara(Long alunoId) {
        return fichas.existsByAlunoId(alunoId);
    }
}
