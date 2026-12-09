package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDateTime;

/**
 * Respostas a um pedido de ficha: o professor aprova (criando a ficha com os parâmetros que ele definiu,
 * pelas mesmas regras de CriarFicha) ou recusa com o motivo; o aluno pode cancelar enquanto está pendente.
 */
public class ResponderSolicitacao {
    private final Transacao transacao;
    private final SolicitacaoDeFichaRepository solicitacoes;
    private final CriarFicha criarFicha;

    public ResponderSolicitacao(Transacao transacao, SolicitacaoDeFichaRepository solicitacoes, CriarFicha criarFicha) {
        this.transacao = transacao;
        this.solicitacoes = solicitacoes;
        this.criarFicha = criarFicha;
    }

    public Ficha aprovar(Long solicitacaoId, FichaComando ficha) {
        return transacao.executar(() -> {
            SolicitacaoDeFicha s = carregar(solicitacaoId);
            s.garantirPendente();
            if (ficha.alunoId() == null || !ficha.alunoId().equals(s.alunoId())) {
                throw new RegraDeTreinoViolada("A ficha precisa ser do aluno que fez o pedido");
            }
            Ficha criada = criarFicha.executar(ficha);
            s.aprovar(criada, LocalDateTime.now());
            solicitacoes.salvar(s);
            return criada;
        });
    }

    public SolicitacaoDeFicha recusar(Long solicitacaoId, Long professorQueResponde, String motivo) {
        return transacao.executar(() -> {
            SolicitacaoDeFicha s = carregar(solicitacaoId);
            s.recusar(professorQueResponde, motivo, LocalDateTime.now());
            return solicitacoes.salvar(s);
        });
    }

    public SolicitacaoDeFicha cancelar(Long alunoId, Long solicitacaoId) {
        return transacao.executar(() -> {
            SolicitacaoDeFicha s = carregar(solicitacaoId);
            s.cancelar(alunoId, LocalDateTime.now());
            return solicitacoes.salvar(s);
        });
    }

    private SolicitacaoDeFicha carregar(Long id) {
        return solicitacoes.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Pedido não encontrado"));
    }
}
