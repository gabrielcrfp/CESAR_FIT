package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

public class ExcluirInstrutor {
    private final Transacao transacao;
    private final InstrutorRepository instrutores;
    private final FichaRepository fichas;
    private final SolicitacaoDeFichaRepository solicitacoes;

    public ExcluirInstrutor(Transacao transacao, InstrutorRepository instrutores, FichaRepository fichas,
            SolicitacaoDeFichaRepository solicitacoes) {
        this.transacao = transacao;
        this.instrutores = instrutores;
        this.fichas = fichas;
        this.solicitacoes = solicitacoes;
    }

    public void executar(Long id) {
        transacao.executar(() -> {
            instrutores.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Instrutor não encontrado"));
            if (fichas.algumaDoInstrutor(id) || solicitacoes.existemParaInstrutor(id)) {
                throw new RegraDeTreinoViolada("Instrutor com fichas ou pedidos de alunos vinculados não pode ser excluído; altere a situação para INATIVO");
            }
            instrutores.excluir(id);
            return null;
        });
    }
}
