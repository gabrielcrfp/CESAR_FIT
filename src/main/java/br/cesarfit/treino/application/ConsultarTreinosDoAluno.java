package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDate;
import java.util.List;

/** Histórico de treinos do aluno, com o resumo (semana, último treino e próxima divisão sugerida). */
public class ConsultarTreinosDoAluno {
    public record Consulta(ResumoDosTreinos resumo, List<ExecucaoDeTreino> execucoes) {}

    private final FichaRepository fichas;
    private final ExecucaoDeTreinoRepository execucoes;

    public ConsultarTreinosDoAluno(FichaRepository fichas, ExecucaoDeTreinoRepository execucoes) {
        this.fichas = fichas;
        this.execucoes = execucoes;
    }

    public Consulta executar(Long alunoId) {
        List<Ficha> vigentes = fichas.doAluno(alunoId).stream().filter(Ficha::vigente).toList();
        List<ExecucaoDeTreino> doAluno = execucoes.doAluno(alunoId);
        return new Consulta(ResumoDosTreinos.calcular(vigentes, doAluno, LocalDate.now()), doAluno);
    }
}
