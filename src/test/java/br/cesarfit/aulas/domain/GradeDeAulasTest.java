package br.cesarfit.aulas.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class GradeDeAulasTest {
    static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 10, 9, 0);
    static final LocalDate DIA = LocalDate.of(2026, 11, 12);

    static Aula aula(Long id, String nome, long salaId, long instrutorId, String inicio, String fim) {
        Aula aula = Aula.agendar(new DadosDaAula(nome, 1L, salaId, 20, instrutorId, DIA,
                new PeriodoAula(LocalTime.parse(inicio), LocalTime.parse(fim)), 10), AGORA);
        aula.identificar(id);
        return aula;
    }

    @Test
    void periodosSobrepostosEmSequencia() {
        var noveAsDez = new PeriodoAula(LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertTrue(noveAsDez.sobrepoe(new PeriodoAula(LocalTime.of(9, 30), LocalTime.of(10, 30))));
        assertFalse(noveAsDez.sobrepoe(new PeriodoAula(LocalTime.of(10, 0), LocalTime.of(11, 0))));
    }

    @Test
    void periodoPrecisaTerDuracaoValida() {
        assertThrows(RegraDeAulaViolada.class, () -> new PeriodoAula(LocalTime.of(10, 0), LocalTime.of(10, 0)));
        assertThrows(RegraDeAulaViolada.class, () -> new PeriodoAula(LocalTime.of(10, 0), LocalTime.of(10, 10)));
        assertThrows(RegraDeAulaViolada.class, () -> new PeriodoAula(LocalTime.of(8, 0), LocalTime.of(12, 30)));
    }

    @Test
    void instrutorNaoDaDuasAulasAoMesmoTempo() {
        Aula pilates = aula(1L, "Pilates", 2, 7, "19:30", "20:30");
        Aula funcional = aula(2L, "Funcional", 1, 7, "19:00", "20:00");
        var erro = assertThrows(RegraDeAulaViolada.class, () -> GradeDeAulas.verificarChoques(funcional, List.of(pilates)));
        assertEquals("O instrutor já tem outra aula nesse horário: Pilates (12/11/2026, 19:30–20:30)", erro.getMessage());
    }

    @Test
    void salaNaoRecebeDuasAulasAoMesmoTempo() {
        Aula pilates = aula(1L, "Pilates", 1, 8, "19:30", "20:30");
        Aula funcional = aula(2L, "Funcional", 1, 7, "19:00", "20:00");
        var erro = assertThrows(RegraDeAulaViolada.class, () -> GradeDeAulas.verificarChoques(funcional, List.of(pilates)));
        assertTrue(erro.getMessage().startsWith("A sala já está ocupada nesse horário"));
    }

    @Test
    void aulaCanceladaNaoOcupaAAgenda() {
        Aula pilates = aula(1L, "Pilates", 1, 7, "19:30", "20:30");
        pilates.cancelar(AGORA);
        assertDoesNotThrow(() -> GradeDeAulas.verificarChoques(aula(2L, "Funcional", 1, 7, "19:00", "20:00"),
                List.of(pilates)));
    }

    @Test
    void alunoNaoTemReservaEmDuasAulasAoMesmoTempo() {
        Aula pilates = aula(1L, "Pilates", 2, 8, "19:30", "20:30");
        pilates.reservar(10L, "Mariana", AGORA);
        Aula funcional = aula(2L, "Funcional", 1, 7, "19:00", "20:00");
        var erro = assertThrows(RegraDeAulaViolada.class,
                () -> GradeDeAulas.verificarAgendaDoAluno(funcional, 10L, "Mariana", List.of(pilates)));
        assertEquals("Mariana já tem reserva em outra aula nesse horário: Pilates (12/11/2026, 19:30–20:30)",
                erro.getMessage());
    }

    @Test
    void especialidadeDoInstrutorSemDiferenciarMaiusculasEAcentos() {
        assertTrue(GradeDeAulas.instrutorAtende("Yoga, Pilátes", "pilates"));
        assertTrue(GradeDeAulas.instrutorAtende("Funcional e Spinning", "SPINNING"));
        assertFalse(GradeDeAulas.instrutorAtende("Musculação", "Funcional"));
        assertFalse(GradeDeAulas.instrutorAtende("", "Funcional"));
    }
}
