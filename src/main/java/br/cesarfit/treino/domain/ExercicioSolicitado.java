package br.cesarfit.treino.domain;

/** Exercício que o aluno escolheu e em qual divisão quer fazê-lo. Os parâmetros ficam com o professor. */
public record ExercicioSolicitado(Long exercicioId, Divisao divisao) {
    public ExercicioSolicitado {
        if (exercicioId == null) throw new RegraDeTreinoViolada("A seleção de exercícios é inválida");
        if (divisao == null) divisao = Divisao.A;
    }
}
