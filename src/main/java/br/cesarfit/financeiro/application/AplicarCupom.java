package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.domain.Cupom;
import br.cesarfit.financeiro.domain.CupomRepository;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import java.time.Clock;
import java.time.LocalDate;

/**
 * Aplica um cupom de desconto em uma mensalidade; mensalidade e cupom são salvos juntos.
 * Aluno com alguma mensalidade vencida não usa cupom até regularizar.
 */
public class AplicarCupom {
    private final TransacaoFinanceira transacao;
    private final MensalidadeRepository mensalidades;
    private final CupomRepository cupons;
    private final Clock relogio;

    public AplicarCupom(TransacaoFinanceira transacao, MensalidadeRepository mensalidades, CupomRepository cupons,
            Clock relogio) {
        this.transacao = transacao;
        this.mensalidades = mensalidades;
        this.cupons = cupons;
        this.relogio = relogio;
    }

    public Mensalidade executar(Long mensalidadeId, String codigo) {
        return transacao.executar(() -> {
            Mensalidade mensalidade = mensalidades.porId(mensalidadeId)
                    .orElseThrow(() -> new ErroFinanceiro("Mensalidade não encontrada"));
            Cupom cupom = cupons.porCodigo(Cupom.normalizar(codigo))
                    .orElseThrow(() -> new ErroFinanceiro("Cupom não encontrado: " + Cupom.normalizar(codigo)));
            LocalDate hoje = LocalDate.now(relogio);
            boolean alunoComVencida = mensalidades.doAluno(mensalidade.alunoId()).stream()
                    .anyMatch(m -> !m.id().equals(mensalidade.id()) && m.vencidaEm(hoje));
            if (alunoComVencida) {
                throw new ErroFinanceiro("Aluno com mensalidade vencida não pode usar cupom: regularize antes");
            }
            mensalidade.aplicarCupom(cupom, hoje);
            cupons.salvar(cupom);
            return mensalidades.salvar(mensalidade);
        });
    }
}
