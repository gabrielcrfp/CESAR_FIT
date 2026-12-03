package br.cesarfit.financeiro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CupomEDespesaTest {
    private final LocalDate hoje = LocalDate.of(2026, 12, 15);

    @Test
    void cupomNormalizaOCodigoEValidaOsLimites() {
        assertEquals("NATAL20", Cupom.criar(" natal20 ", 20, hoje, 1, hoje).codigo());
        assertThrows(ErroFinanceiro.class, () -> Cupom.criar("N1", 10, hoje, 1, hoje));
        assertThrows(ErroFinanceiro.class, () -> Cupom.criar("NATAL60", 60, hoje, 1, hoje));
        assertThrows(ErroFinanceiro.class, () -> Cupom.criar("NATAL20", 20, hoje.minusDays(1), 1, hoje));
        assertThrows(ErroFinanceiro.class, () -> Cupom.criar("NATAL20", 20, hoje, 0, hoje));
    }

    @Test
    void cupomMudaDeSituacao() {
        Cupom cupom = Cupom.criar("NATAL20", 20, hoje.plusDays(5), 1, hoje);
        assertEquals(SituacaoCupom.ATIVO, cupom.situacao(hoje));
        assertEquals(SituacaoCupom.EXPIRADO, cupom.situacao(hoje.plusDays(6)));
        cupom.registrarUso(hoje);
        assertEquals(SituacaoCupom.ESGOTADO, cupom.situacao(hoje));
        cupom.desativar();
        assertEquals(SituacaoCupom.DESATIVADO, cupom.situacao(hoje));
    }

    @Test
    void despesaValidaValorDataEFornecedor() {
        Dinheiro cem = Dinheiro.de("100,00");
        assertThrows(ErroFinanceiro.class, () -> Despesa.registrar("Conta de luz", Dinheiro.ZERO,
                CategoriaDespesa.ENERGIA, hoje, null, hoje));
        assertThrows(ErroFinanceiro.class, () -> Despesa.registrar("Conta de luz", cem,
                CategoriaDespesa.ENERGIA, hoje.plusDays(1), null, hoje));
        assertThrows(ErroFinanceiro.class, () -> Despesa.registrar("Conta de luz", cem,
                CategoriaDespesa.ENERGIA, hoje.minusMonths(2), null, hoje));
        assertThrows(ErroFinanceiro.class, () -> Despesa.registrar("Troca de cabo", cem,
                CategoriaDespesa.MANUTENCAO, hoje, " ", hoje));
    }

    @Test
    void despesaDoMesAnteriorNaoPodeSerAlterada() {
        Despesa despesa = Despesa.registrar("Aluguel novembro", Dinheiro.de("2500,00"), CategoriaDespesa.ALUGUEL,
                hoje.minusMonths(1), null, hoje);
        assertThrows(ErroFinanceiro.class, () -> despesa.exigirCompetenciaAberta(hoje));
    }

    @Test
    void dinheiroNaoTemErroDeCentavos() {
        assertEquals(Dinheiro.de("10,20"), Dinheiro.de("102,00").percentual(new java.math.BigDecimal("10")));
        assertEquals("R$ 1.234,50", Dinheiro.de("1234,5").toString());
    }

    @Test
    void cupomAlteradoRespeitaUsosJaFeitos() {
        Cupom cupom = Cupom.criar("NATAL20", 20, hoje.plusDays(5), 3, hoje);
        cupom.alterar(25, hoje.plusDays(10), 5, hoje);
        assertEquals(25, cupom.percentual());
        cupom.registrarUso(hoje);
        cupom.registrarUso(hoje);
        assertThrows(ErroFinanceiro.class, () -> cupom.alterar(30, hoje.plusDays(10), 5, hoje));
        assertThrows(ErroFinanceiro.class, () -> cupom.alterar(25, hoje.plusDays(10), 1, hoje));
        assertThrows(ErroFinanceiro.class, () -> cupom.alterar(25, hoje.minusDays(1), 5, hoje));
        assertThrows(ErroFinanceiro.class, cupom::exigirQuePodeSerExcluido);
        cupom.desativar();
        assertThrows(ErroFinanceiro.class, () -> cupom.alterar(25, hoje.plusDays(10), 5, hoje));
    }

    @Test
    void despesaQueSeRepetePorParcelasTerminaNoPrazo() {
        Despesa primeira = Despesa.registrar("Esteira nova", Dinheiro.de("500,00"), CategoriaDespesa.OUTROS,
                hoje.withDayOfMonth(31), null, hoje.withDayOfMonth(31));
        DespesaRecorrente r = DespesaRecorrente.aPartirDe(primeira,
                new Repeticao(Repeticao.Tipo.PARCELAS, 3, false));
        java.time.YearMonth dez = java.time.YearMonth.from(hoje);
        assertEquals("Parcela 1 de 3", r.descricaoDaRepeticao(dez));
        assertEquals("Parcela 3 de 3", r.descricaoDaRepeticao(dez.plusMonths(2)));
        assertEquals(true, r.valeEm(dez.plusMonths(2)));
        assertEquals(false, r.valeEm(dez.plusMonths(3)));
        assertEquals(LocalDate.of(2027, 2, 28), r.vencimentoEm(java.time.YearMonth.of(2027, 2)));
        r.encerrar();
        assertEquals(false, r.valeEm(dez.plusMonths(1)));
        assertThrows(ErroFinanceiro.class, () -> new Repeticao(Repeticao.Tipo.PARCELAS, 1, false));
    }

    @Test
    void trocaDePlanoFicaNoHistorico() {
        PlanoDeCobranca plano = PlanoDeCobranca.doPlanoDaMatricula(7L, 1L);
        plano.trocarPara(2L, hoje);
        plano.trocarPara(3L, hoje.plusDays(1));
        assertEquals(3L, plano.planoId());
        assertEquals(2, plano.trocas().size());
        assertEquals(new TrocaDePlano(hoje, 1L, 2L), plano.trocas().get(0));
        assertThrows(ErroFinanceiro.class, () -> plano.trocarPara(3L, hoje));
    }
}
