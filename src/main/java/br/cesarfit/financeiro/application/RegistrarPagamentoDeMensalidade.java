package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.domain.Dinheiro;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import br.cesarfit.financeiro.domain.PagamentoMensalidade;
import br.cesarfit.financeiro.domain.PoliticaDeEncargos;
import java.time.Clock;
import java.time.LocalDate;

/** Regularização: recebe um pagamento parcial ou integral; a data não pode ser futura. */
public class RegistrarPagamentoDeMensalidade {
    public record Resultado(Mensalidade mensalidade, PagamentoMensalidade pagamento) {
    }

    private final TransacaoFinanceira transacao;
    private final MensalidadeRepository mensalidades;
    private final PoliticaDeEncargos politica;
    private final Clock relogio;

    public RegistrarPagamentoDeMensalidade(TransacaoFinanceira transacao, MensalidadeRepository mensalidades,
            PoliticaDeEncargos politica, Clock relogio) {
        this.transacao = transacao;
        this.mensalidades = mensalidades;
        this.politica = politica;
        this.relogio = relogio;
    }

    public Resultado executar(Long mensalidadeId, Dinheiro valor, LocalDate data) {
        return transacao.executar(() -> {
            LocalDate hoje = LocalDate.now(relogio);
            LocalDate quando = data == null ? hoje : data;
            if (quando.isAfter(hoje)) throw new ErroFinanceiro("A data do pagamento não pode estar no futuro");
            Mensalidade mensalidade = mensalidades.porId(mensalidadeId)
                    .orElseThrow(() -> new ErroFinanceiro("Mensalidade não encontrada"));
            PagamentoMensalidade pagamento = mensalidade.pagar(valor, quando, politica);
            return new Resultado(mensalidades.salvar(mensalidade), pagamento);
        });
    }
}
