package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class ConsultarAvaliacoes {
    private final AvaliacaoRepository avaliacoes;
    private final AlunosPort alunos;

    public ConsultarAvaliacoes(AvaliacaoRepository avaliacoes, AlunosPort alunos) {
        this.avaliacoes = avaliacoes;
        this.alunos = alunos;
    }

    /** Avaliações do aluno, por medida e data. */
    @Transactional(readOnly = true)
    public List<Avaliacao> doAluno(Long alunoId) {
        return avaliacoes.porAluno(alunos.confirmar(alunoId));
    }
}
