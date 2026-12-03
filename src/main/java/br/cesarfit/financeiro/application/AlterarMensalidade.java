package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import java.time.Clock;
import java.time.LocalDate;

/** Altera o vencimento de uma mensalidade em aberto. A troca de plano fica em {@link TrocarPlanoDaCobranca}. */
public class AlterarMensalidade {
    private final TransacaoFinanceira transacao;
    private final MensalidadeRepository mensalidades;
    private final Clock relogio;

    public AlterarMensalidade(TransacaoFinanceira transacao, MensalidadeRepository mensalidades, Clock relogio) {
        this.transacao = transacao;
        this.mensalidades = mensalidades;
        this.relogio = relogio;
    }

    public Mensalidade executar(Long mensalidadeId, LocalDate vencimento) {
        return transacao.executar(() -> {
            Mensalidade mensalidade = mensalidades.porId(mensalidadeId)
                    .orElseThrow(() -> new ErroFinanceiro("Mensalidade não encontrada"));
            mensalidade.alterarVencimento(vencimento, LocalDate.now(relogio));
            return mensalidades.salvar(mensalidade);
        });
    }
}
