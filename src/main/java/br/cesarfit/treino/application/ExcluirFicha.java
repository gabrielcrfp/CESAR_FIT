package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

public class ExcluirFicha {
    private final Transacao transacao;
    private final FichaRepository fichas;

    public ExcluirFicha(Transacao transacao, FichaRepository fichas) {
        this.transacao = transacao;
        this.fichas = fichas;
    }

    public void executar(Long id) {
        transacao.executar(() -> {
            Ficha ficha = fichas.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Ficha não encontrada"));
            ficha.garantirQuePodeSerExcluida();
            fichas.excluir(id);
            return null;
        });
    }
}
