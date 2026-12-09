package br.cesarfit.aulas.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Check-in, chamada, estados da reserva (State) e políticas (Strategy). */
class PresencaEFaltasTest {
    static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 10, 9, 0);
    static final LocalDate DIA = LocalDate.of(2026, 11, 12);
    static final LocalDateTime INICIO = LocalDateTime.of(2026, 11, 12, 19, 0);

    long proximoId = 100;

    Aula aula(int vagas) {
        return Aula.agendar(new DadosDaAula("Funcional", 1L, 2L, 20, 3L, DIA,
                new PeriodoAula(LocalTime.of(19, 0), LocalTime.of(20, 0)), vagas), AGORA);
    }

    Reserva reservar(Aula aula, long alunoId) {
        Reserva reserva = aula.reservar(alunoId, "Aluno " + alunoId, AGORA.plusMinutes(proximoId));
        reserva.identificar(proximoId++);
        return reserva;
    }

    @Test
    void checkinAbre15MinutosAntesDoInicio() {
        Aula aula = aula(5);
        Reserva mariana = reservar(aula, 10);
        var erro = assertThrows(RegraDeAulaViolada.class, () -> aula.registrarPresenca(mariana.id(), INICIO.minusMinutes(16)));
        assertEquals("O check-in só abre 15 minutos antes do início da aula", erro.getMessage());
        aula.registrarPresenca(mariana.id(), INICIO.minusMinutes(15));
        assertEquals(EstadoReserva.PRESENTE, mariana.estado());
    }

    @Test
    void quemEstaNaFilaNaoFazCheckin() {
        Aula aula = aula(1);
        reservar(aula, 10);
        Reserva rafael = reservar(aula, 11);
        var erro = assertThrows(RegraDeAulaViolada.class, () -> aula.registrarPresenca(rafael.id(), INICIO));
        assertEquals("Quem está na fila de espera não tem vaga para registrar presença", erro.getMessage());
    }

    @Test
    void presencaNaoSeRegistraDuasVezesNemPodeSerCancelada() {
        Aula aula = aula(5);
        Reserva mariana = reservar(aula, 10);
        aula.registrarPresenca(mariana.id(), INICIO);
        assertThrows(RegraDeAulaViolada.class, () -> aula.registrarPresenca(mariana.id(), INICIO));
        var erro = assertThrows(RegraDeAulaViolada.class,
                () -> aula.cancelarReserva(mariana.id(), INICIO.minusMinutes(10), (a, r, agora) -> {}));
        assertEquals("A presença já foi registrada; a reserva não pode ser cancelada", erro.getMessage());
    }

    @Test
    void fecharChamadaDaFaltaParaQuemNaoFezCheckinEEncerraAFila() {
        Aula aula = aula(2);
        Reserva mariana = reservar(aula, 10);
        Reserva rafael = reservar(aula, 11);
        Reserva julia = reservar(aula, 12);
        aula.registrarPresenca(mariana.id(), INICIO);

        aula.fecharChamada(INICIO.plusMinutes(70));

        assertEquals(EstadoAula.REALIZADA, aula.estado());
        assertEquals(EstadoReserva.PRESENTE, mariana.estado());
        assertEquals(EstadoReserva.FALTA, rafael.estado());
        assertEquals(EstadoReserva.CANCELADA, julia.estado());
        assertEquals(Reserva.MOTIVO_SEM_VAGA, julia.motivoCancelamento());
        assertEquals(List.of(DIA), aula.faltasDo(11L));
    }

    @Test
    void chamadaSoFechaDepoisQueAAulaComecaEUmaVezSo() {
        Aula aula = aula(2);
        var erro = assertThrows(RegraDeAulaViolada.class, () -> aula.fecharChamada(INICIO.minusMinutes(1)));
        assertEquals("A chamada só pode ser fechada depois que a aula começa", erro.getMessage());
        aula.fecharChamada(INICIO);
        assertThrows(RegraDeAulaViolada.class, () -> aula.fecharChamada(INICIO.plusMinutes(5)));
    }

    @Test
    void aulaRealizadaNaoAceitaCheckinCancelamentoNemReserva() {
        Aula aula = aula(2);
        Reserva mariana = reservar(aula, 10);
        aula.fecharChamada(INICIO.plusMinutes(70));
        var erro = assertThrows(RegraDeAulaViolada.class, () -> aula.registrarPresenca(mariana.id(), INICIO.plusMinutes(71)));
        assertEquals("A chamada desta aula já foi fechada", erro.getMessage());
        assertThrows(RegraDeAulaViolada.class, () -> aula.cancelar(INICIO.plusMinutes(71)));
        assertThrows(RegraDeAulaViolada.class, () -> aula.alterar(
                new DadosDaAula("Funcional", 1L, 2L, 20, 3L, DIA.plusDays(7),
                        new PeriodoAula(LocalTime.of(19, 0), LocalTime.of(20, 0)), 2), INICIO.plusMinutes(71)));
    }

    @Test
    void estadosRecusamTransicoesSemSentido() {
        assertThrows(RegraDeAulaViolada.class, EstadoReserva.CANCELADA::aoCancelar);
        assertThrows(RegraDeAulaViolada.class, EstadoReserva.FALTA::aoCancelar);
        assertThrows(IllegalStateException.class, EstadoReserva.CONFIRMADA::aoConfirmar);
        assertEquals(EstadoReserva.FALTA, EstadoReserva.CONFIRMADA.aoFecharChamada());
        assertEquals(EstadoReserva.CANCELADA, EstadoReserva.FILA.aoFecharChamada());
        assertTrue(EstadoReserva.PRESENTE.ocupaVaga());
        assertFalse(EstadoReserva.FALTA.ativa());
    }

    @Test
    void tresFaltasEmTrintaDiasBloqueiamPorSeteDias() {
        PoliticaDeFaltas politica = LimiteDeFaltasNoPeriodo.PADRAO;
        List<LocalDate> faltas = List.of(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 9));
        assertEquals(Optional.of(LocalDate.of(2026, 11, 16)), politica.liberadoEm(faltas, LocalDate.of(2026, 11, 10)));
        assertEquals(Optional.empty(), politica.liberadoEm(faltas, LocalDate.of(2026, 11, 16)));
    }

    @Test
    void faltasAntigasOuPoucasNaoBloqueiam() {
        PoliticaDeFaltas politica = LimiteDeFaltasNoPeriodo.PADRAO;
        assertEquals(Optional.empty(), politica.liberadoEm(
                List.of(LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 9)), LocalDate.of(2026, 11, 10)));
        assertEquals(Optional.empty(), politica.liberadoEm(
                List.of(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 9)),
                LocalDate.of(2026, 11, 10)));
    }

    @Test
    void outraPoliticaDeCancelamentoMudaOPrazoSemMexerNaAula() {
        Aula aula = aula(5);
        Reserva mariana = reservar(aula, 10);
        LocalDateTime cincoMinutosAntes = INICIO.minusMinutes(5);
        assertFalse(PrazoAntesDoInicio.PADRAO.permite(aula, mariana, cincoMinutosAntes));
        assertTrue(new PrazoAntesDoInicio(2).permite(aula, mariana, cincoMinutosAntes));
        aula.cancelarReserva(mariana.id(), cincoMinutosAntes, new PrazoAntesDoInicio(2));
        assertEquals(EstadoReserva.CANCELADA, mariana.estado());
    }
}
