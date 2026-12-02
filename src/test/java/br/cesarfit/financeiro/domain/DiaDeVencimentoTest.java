package br.cesarfit.financeiro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DiaDeVencimentoTest {

    @Test
    void venceNoMesmoDiaDaContratacao() {
        DiaDeVencimento dia = DiaDeVencimento.daContratacao(LocalDate.of(2026, 10, 17));
        assertEquals(LocalDate.of(2027, 1, 17), dia.em(YearMonth.of(2027, 1)));
    }

    @Test
    void emMesMaisCurtoVenceNoUltimoDia() {
        DiaDeVencimento dia = DiaDeVencimento.daContratacao(LocalDate.of(2026, 10, 31));
        assertEquals(LocalDate.of(2026, 11, 30), dia.em(YearMonth.of(2026, 11)));
        assertEquals(LocalDate.of(2027, 2, 28), dia.em(YearMonth.of(2027, 2)));
        assertEquals(LocalDate.of(2027, 3, 31), dia.em(YearMonth.of(2027, 3)));
    }

    @Test
    void semDataDeContratacaoUsaODiaPadrao() {
        assertEquals(LocalDate.of(2027, 1, DiaDeVencimento.PADRAO),
                DiaDeVencimento.daContratacao(null).em(YearMonth.of(2027, 1)));
    }

    @Test
    void diaForaDoMesERecusado() {
        assertThrows(ErroFinanceiro.class, () -> new DiaDeVencimento(0));
        assertThrows(ErroFinanceiro.class, () -> new DiaDeVencimento(32));
    }

    @Test
    void entraNaJanelaQuemVenceNosProximosDias() {
        LocalDate hoje = LocalDate.of(2026, 12, 2);
        DiaDeVencimento dia5 = new DiaDeVencimento(5);
        assertEquals(Optional.of(LocalDate.of(2026, 12, 5)), dia5.vencimentoEntre(hoje, hoje.plusDays(7)));
        DiaDeVencimento dia20 = new DiaDeVencimento(20);
        assertEquals(Optional.empty(), dia20.vencimentoEntre(hoje, hoje.plusDays(7)));
    }

    @Test
    void vencimentoQueJaPassouNoMesNaoEntra() {
        LocalDate hoje = LocalDate.of(2026, 12, 2);
        assertEquals(Optional.empty(), new DiaDeVencimento(1).vencimentoEntre(hoje, hoje.plusDays(7)));
    }

    @Test
    void janelaQueAtravessaOMesPegaOMesSeguinte() {
        LocalDate hoje = LocalDate.of(2026, 12, 28);
        assertEquals(Optional.of(LocalDate.of(2027, 1, 2)),
                new DiaDeVencimento(2).vencimentoEntre(hoje, hoje.plusDays(7)));
        LocalDate fimDeJaneiro = LocalDate.of(2027, 1, 27);
        assertEquals(Optional.of(LocalDate.of(2027, 1, 31)),
                new DiaDeVencimento(31).vencimentoEntre(fimDeJaneiro, fimDeJaneiro.plusDays(7)));
        LocalDate fimDeFevereiro = LocalDate.of(2027, 2, 25);
        assertEquals(Optional.of(LocalDate.of(2027, 2, 28)),
                new DiaDeVencimento(31).vencimentoEntre(fimDeFevereiro, fimDeFevereiro.plusDays(7)));
    }
}
