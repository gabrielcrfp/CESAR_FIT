package br.cesarfit.aulas.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AulaTest {
    static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 10, 9, 0);
    static final LocalDate DIA = LocalDate.of(2026, 11, 12);

    long proximoId;

    @BeforeEach
    void reiniciar() {
        proximoId = 100;
    }

    static DadosDaAula dados(int capacidade) {
        return new DadosDaAula("Funcional", 1L, 2L, 20, 3L, DIA,
                new PeriodoAula(LocalTime.of(19, 0), LocalTime.of(20, 0)), capacidade);
    }

    Reserva reservar(Aula aula, long alunoId, String nome) {
        Reserva reserva = aula.reservar(alunoId, nome, AGORA.plusMinutes(proximoId));
        reserva.identificar(proximoId++);
        return reserva;
    }

    @Test
    void agendaAulaAbertaComTodasAsVagasLivres() {
        Aula aula = Aula.agendar(dados(12), AGORA);
        assertEquals(EstadoAula.ABERTA, aula.estado());
        assertEquals(12, aula.vagasLivres());
    }

    @Test
    void capacidadeNaoPassaDoLimiteDaSala() {
        var erro = assertThrows(RegraDeAulaViolada.class, () -> Aula.agendar(dados(21), AGORA));
        assertEquals("A capacidade não pode passar do limite da sala (20 pessoas)", erro.getMessage());
    }

    @Test
    void capacidadePrecisaSerPositiva() {
        assertThrows(RegraDeAulaViolada.class, () -> Aula.agendar(dados(0), AGORA));
    }

    @Test
    void aulaPrecisaSerNoFuturo() {
        var erro = assertThrows(RegraDeAulaViolada.class,
                () -> Aula.agendar(dados(10), LocalDateTime.of(2026, 11, 12, 19, 0)));
        assertEquals("A aula precisa ser agendada para uma data e horário futuros", erro.getMessage());
    }

    @Test
    void comVagaConfirmaESemVagaVaiParaAFilaPorOrdemDeChegada() {
        Aula aula = Aula.agendar(dados(1), AGORA);
        Reserva mariana = reservar(aula, 10, "Mariana");
        Reserva rafael = reservar(aula, 11, "Rafael");
        Reserva julia = reservar(aula, 12, "Júlia");
        assertEquals(EstadoReserva.CONFIRMADA, mariana.estado());
        assertEquals(EstadoReserva.FILA, rafael.estado());
        assertEquals(1, aula.posicaoNaFila(rafael));
        assertEquals(2, aula.posicaoNaFila(julia));
    }

    @Test
    void alunoNaoReservaDuasVezesNaMesmaAula() {
        Aula aula = Aula.agendar(dados(5), AGORA);
        reservar(aula, 10, "Mariana");
        var erro = assertThrows(RegraDeAulaViolada.class, () -> aula.reservar(10L, "Mariana", AGORA));
        assertEquals("Mariana já tem vaga confirmada nesta aula", erro.getMessage());
    }

    @Test
    void cancelarVagaConfirmadaPromoveOPrimeiroDaFila() {
        Aula aula = Aula.agendar(dados(1), AGORA);
        Reserva mariana = reservar(aula, 10, "Mariana");
        Reserva rafael = reservar(aula, 11, "Rafael");
        reservar(aula, 12, "Júlia");

        Optional<Reserva> promovida = aula.cancelarReserva(mariana.id(), AGORA, PrazoAntesDoInicio.PADRAO);

        assertEquals(EstadoReserva.CANCELADA, mariana.estado());
        assertEquals(Optional.of(rafael), promovida);
        assertEquals(EstadoReserva.CONFIRMADA, rafael.estado());
        assertEquals(1, aula.fila().size());
    }

    @Test
    void sairDaFilaNaoPromoveNinguem() {
        Aula aula = Aula.agendar(dados(1), AGORA);
        reservar(aula, 10, "Mariana");
        Reserva rafael = reservar(aula, 11, "Rafael");
        assertTrue(aula.cancelarReserva(rafael.id(), AGORA, PrazoAntesDoInicio.PADRAO).isEmpty());
        assertEquals(0, aula.vagasLivres());
    }

    @Test
    void vagaConfirmadaSoPodeSerCanceladaAte30MinutosAntes() {
        Aula aula = Aula.agendar(dados(5), AGORA);
        Reserva mariana = reservar(aula, 10, "Mariana");
        var erro = assertThrows(RegraDeAulaViolada.class,
                () -> aula.cancelarReserva(mariana.id(), LocalDateTime.of(2026, 11, 12, 18, 31), PrazoAntesDoInicio.PADRAO));
        assertEquals("A vaga confirmada só pode ser cancelada até 30 minutos antes do início da aula", erro.getMessage());
        assertTrue(aula.cancelarReserva(mariana.id(), LocalDateTime.of(2026, 11, 12, 18, 30), PrazoAntesDoInicio.PADRAO).isEmpty());
    }

    @Test
    void quemEstaNaFilaPodeSairAteOInicio() {
        Aula aula = Aula.agendar(dados(1), AGORA);
        reservar(aula, 10, "Mariana");
        Reserva rafael = reservar(aula, 11, "Rafael");
        aula.cancelarReserva(rafael.id(), LocalDateTime.of(2026, 11, 12, 18, 59), PrazoAntesDoInicio.PADRAO);
        assertEquals(EstadoReserva.CANCELADA, rafael.estado());
    }

    @Test
    void reservasEncerramQuandoAAulaComeca() {
        Aula aula = Aula.agendar(dados(5), AGORA);
        var erro = assertThrows(RegraDeAulaViolada.class,
                () -> aula.reservar(10L, "Mariana", LocalDateTime.of(2026, 11, 12, 19, 0)));
        assertEquals("As reservas desta aula estão encerradas: ela já começou", erro.getMessage());
    }

    @Test
    void cancelarAulaAvisaOOuvinteQueCancelaVagasEFila() {
        Aula aula = Aula.agendar(dados(1), AGORA);
        Reserva mariana = reservar(aula, 10, "Mariana");
        Reserva rafael = reservar(aula, 11, "Rafael");
        aula.cancelar(AGORA);
        new CancelamentoDasReservas().aulaCancelada(aula);
        assertEquals(EstadoAula.CANCELADA, aula.estado());
        assertEquals(EstadoReserva.CANCELADA, mariana.estado());
        assertEquals(EstadoReserva.CANCELADA, rafael.estado());
        assertEquals(Reserva.MOTIVO_AULA_CANCELADA, rafael.motivoCancelamento());
        assertThrows(RegraDeAulaViolada.class, () -> aula.reservar(12L, "Júlia", AGORA));
    }

    @Test
    void capacidadeNaoFicaAbaixoDasVagasConfirmadas() {
        Aula aula = Aula.agendar(dados(2), AGORA);
        reservar(aula, 10, "Mariana");
        reservar(aula, 11, "Rafael");
        var erro = assertThrows(RegraDeAulaViolada.class, () -> aula.alterar(dados(1), AGORA));
        assertEquals("A capacidade não pode ficar abaixo das 2 vagas já confirmadas", erro.getMessage());
    }

    @Test
    void aumentarACapacidadeChamaAFila() {
        Aula aula = Aula.agendar(dados(1), AGORA);
        reservar(aula, 10, "Mariana");
        Reserva rafael = reservar(aula, 11, "Rafael");
        aula.alterar(dados(2), AGORA);
        assertEquals(EstadoReserva.CONFIRMADA, rafael.estado());
    }

    @Test
    void aulaSemHorarioNaoAceitaReservas() {
        Aula antiga = Aula.reconstituir(1L, "Yoga", 1L, null, null, null, null, 10, EstadoAula.ABERTA,
                java.util.List.of());
        var erro = assertThrows(RegraDeAulaViolada.class, () -> antiga.reservar(10L, "Mariana", AGORA));
        assertTrue(erro.getMessage().startsWith("Esta aula não tem data e horário definidos"));
    }
}
