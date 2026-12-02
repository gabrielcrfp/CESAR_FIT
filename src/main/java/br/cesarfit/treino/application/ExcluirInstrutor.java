package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

public class ExcluirInstrutor {
    private final Transacao transacao;
    private final InstrutorRepository instrutores;
    private final FichaRepository fichas;

    public ExcluirInstrutor(Transacao transacao, InstrutorRepository instrutores, FichaRepository fichas) {
        this.transacao = transacao;
        this.instrutores = instrutores;
        this.fichas = fichas;
    }

    public void executar(Long id) {
        transacao.executar(() -> {
            instrutores.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Instrutor não encontrado"));
            if (fichas.algumaDoInstrutor(id)) {
                throw new RegraDeTreinoViolada("Instrutor com fichas vinculadas não pode ser excluído; altere a situação para INATIVO");
            }
            instrutores.excluir(id);
            return null;
        });
    }
}
