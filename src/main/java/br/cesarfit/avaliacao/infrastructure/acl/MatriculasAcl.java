package br.cesarfit.avaliacao.infrastructure.acl;

import br.cesarfit.Repositorio;
import br.cesarfit.VinculosDeAluno;
import br.cesarfit.avaliacao.application.AlunosPort;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import org.springframework.stereotype.Component;

/** Anticorruption layer: isola o contexto de avaliação do modelo Registro de matrículas. */
@Component
public class MatriculasAcl implements AlunosPort, VinculosDeAluno {
    private final Repositorio matriculas;
    private final AvaliacaoRepository avaliacoes;

    public MatriculasAcl(Repositorio matriculas, AvaliacaoRepository avaliacoes) {
        this.matriculas = matriculas;
        this.avaliacoes = avaliacoes;
    }

    @Override
    public Long confirmar(Long alunoId) {
        if (alunoId == null) throw new ErroDeNegocio("Aluno é obrigatório");
        if (!matriculas.existsByIdAndTipo(alunoId, "aluno")) throw new ErroDeNegocio("Aluno não encontrado");
        return alunoId;
    }

    /** Toda meta nasce de uma avaliação do mesmo aluno, então basta consultar as avaliações. */
    @Override
    public boolean existemPara(Long alunoId) {
        return avaliacoes.existeDoAluno(alunoId);
    }
}
