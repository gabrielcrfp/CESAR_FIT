package br.cesarfit.financeiro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class MensalidadeTest {
    private final PoliticaDeEncargos politica = new MultaEJurosDeMora();
    private final LocalDate vencimento = LocalDate.of(2026, 11, 10);

    private Mensalidade mensalidadeDe(String valor) {
        return Mensalidade.gerar(1L, 2L, YearMonth.of(2026, 11), Dinheiro.de(valor), vencimento);
    }

    @Test
    void noPrazoNaoTemEncargos() {
        PrevisaoDeSaldo p = mensalidadeDe("100,00").previsao(vencimento, politica);
        assertEquals(Dinheiro.de("100,00"), p.total());
        assertEquals(0, p.diasDeAtraso());
    }

    @Test
    void dezDiasDeAtrasoCobraMultaDeDoisPorCentoEJurosProporcionais() {
        PrevisaoDeSaldo p = mensalidadeDe("100,00").previsao(vencimento.plusDays(10), politica);
        assertEquals(Dinheiro.de("2,00"), p.multa());
        assertEquals(Dinheiro.de("0,33"), p.juros());
        assertEquals(Dinheiro.de("102,33"), p.total());
    }

    @Test
    void pagamentoParcialAbatePrimeiroOsEncargos() {
        Mensalidade m = mensalidadeDe("100,00");
        PagamentoMensalidade pagamento = m.pagar(Dinheiro.de("50,00"), vencimento.plusDays(10), politica);
        assertEquals(Dinheiro.de("2,33"), pagamento.abatidoDeEncargos());
        assertEquals(Dinheiro.de("47,67"), pagamento.abatidoDoPrincipal());
        assertEquals(Dinheiro.de("52,33"), pagamento.saldoApos());
        assertEquals(SituacaoMensalidade.PARCIAL, m.situacao(vencimento.plusDays(10)));
    }

    @Test
    void jurosContinuamSobreOPrincipalQueSobrou() {
        Mensalidade m = mensalidadeDe("100,00");
        m.pagar(Dinheiro.de("50,00"), vencimento.plusDays(10), politica);
        // mais 30 dias: 1% sobre 52,33 de principal = 0,52; sem nova multa
        PrevisaoDeSaldo p = m.previsao(vencimento.plusDays(40), politica);
        assertEquals(Dinheiro.de("52,85"), p.total());
    }

    @Test
    void quitarZeraOSaldoEImpedeNovosPagamentos() {
        Mensalidade m = mensalidadeDe("100,00");
        m.pagar(Dinheiro.de("102,33"), vencimento.plusDays(10), politica);
        assertEquals(SituacaoMensalidade.QUITADA, m.situacao(vencimento.plusDays(20)));
        ErroFinanceiro erro = assertThrows(ErroFinanceiro.class,
                () -> m.pagar(Dinheiro.de("1,00"), vencimento.plusDays(20), politica));
        assertEquals("Esta mensalidade já está quitada", erro.getMessage());
    }

    @Test
    void naoAceitaPagarMaisQueOSaldo() {
        Mensalidade m = mensalidadeDe("100,00");
        ErroFinanceiro erro = assertThrows(ErroFinanceiro.class,
                () -> m.pagar(Dinheiro.de("200,00"), vencimento, politica));
        assertEquals("O valor pago (R$ 200,00) é maior que o saldo devedor de R$ 100,00", erro.getMessage());
    }

    @Test
    void naoAceitaPagamentoComDataAnteriorAoUltimo() {
        Mensalidade m = mensalidadeDe("100,00");
        m.pagar(Dinheiro.de("10,00"), vencimento.plusDays(5), politica);
        assertThrows(ErroFinanceiro.class, () -> m.pagar(Dinheiro.de("10,00"), vencimento.plusDays(2), politica));
    }

    @Test
    void vencimentoForaDaCompetenciaERecusado() {
        assertThrows(ErroFinanceiro.class, () -> Mensalidade.gerar(1L, 2L, YearMonth.of(2026, 10),
                Dinheiro.de("100,00"), vencimento));
    }

    @Test
    void cupomDaDescontoNoPrincipalUmaUnicaVez() {
        Mensalidade m = mensalidadeDe("100,00");
        Cupom cupom = Cupom.criar("bemvindo10", 10, vencimento.plusDays(30), 5, vencimento.minusDays(5));
        assertEquals(Dinheiro.de("10,00"), m.aplicarCupom(cupom, vencimento.minusDays(1)));
        assertEquals(Dinheiro.de("90,00"), m.principalAberto());
        assertEquals(1, cupom.usos());
        assertThrows(ErroFinanceiro.class, () -> m.aplicarCupom(cupom, vencimento.minusDays(1)));
    }

    @Test
    void cupomNaoValeParaMensalidadeVencida() {
        Mensalidade m = mensalidadeDe("100,00");
        Cupom cupom = Cupom.criar("BEMVINDO10", 10, vencimento.plusDays(30), 5, vencimento.minusDays(5));
        assertThrows(ErroFinanceiro.class, () -> m.aplicarCupom(cupom, vencimento.plusDays(1)));
    }

    @Test
    void mensalidadeEmAbertoPodeMudarDeVencimento() {
        Mensalidade m = mensalidadeDe("100,00");
        LocalDate hoje = vencimento.minusDays(5);
        m.alterarVencimento(vencimento.plusDays(10), hoje);
        assertEquals(vencimento.plusDays(10), m.vencimento());
        assertEquals(Dinheiro.de("100,00"), m.valorOriginal());
    }

    @Test
    void naoMudaVencimentoDeVencidaComPagamentoOuForaDaCompetencia() {
        LocalDate hoje = vencimento.minusDays(5);
        assertThrows(ErroFinanceiro.class,
                () -> mensalidadeDe("100,00").alterarVencimento(vencimento, vencimento.plusDays(1)));
        Mensalidade paga = mensalidadeDe("100,00");
        paga.pagar(Dinheiro.de("10,00"), hoje, politica);
        assertThrows(ErroFinanceiro.class, () -> paga.alterarVencimento(vencimento, hoje));
        assertThrows(ErroFinanceiro.class,
                () -> mensalidadeDe("100,00").alterarVencimento(vencimento.plusMonths(1), hoje));
        assertThrows(ErroFinanceiro.class,
                () -> mensalidadeDe("100,00").alterarVencimento(hoje.minusDays(1), hoje));
    }
}
