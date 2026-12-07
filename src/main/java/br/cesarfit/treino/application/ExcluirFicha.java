package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

public class ExcluirFicha {
    private final Transacao transacao;
    private final FichaRepository fichas;
    private final ExecucaoDeTreinoRepository execucoes;

    public ExcluirFicha(Transacao transacao, FichaRepository fichas, ExecucaoDeTreinoRepository execucoes) {
        this.transacao = transacao;
        this.fichas = fichas;
        this.execucoes = execucoes;
    }

    public void executar(Long id) {
        transacao.executar(() -> {
            Ficha ficha = fichas.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Ficha não encontrada"));
            ficha.garantirQuePodeSerExcluida();
            // O histórico do aluno aponta para a ficha: ela fica guardada.
            if (execucoes.existemParaFicha(id)) {
                throw new RegraDeTreinoViolada("Ficha com treinos registrados pelo aluno não pode ser excluída");
            }
            fichas.excluir(id);
            return null;
        });
    }
}
