package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

public class ExcluirExercicio {
    private final Transacao transacao;
    private final ExercicioRepository exercicios;
    private final FichaRepository fichas;

    public ExcluirExercicio(Transacao transacao, ExercicioRepository exercicios, FichaRepository fichas) {
        this.transacao = transacao;
        this.exercicios = exercicios;
        this.fichas = fichas;
    }

    public void executar(Long id) {
        transacao.executar(() -> {
            exercicios.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Exercício não encontrado"));
            if (fichas.algumaUsaExercicio(id)) {
                throw new RegraDeTreinoViolada("Exercício usado em fichas não pode ser excluído");
            }
            exercicios.excluir(id);
            return null;
        });
    }
}
