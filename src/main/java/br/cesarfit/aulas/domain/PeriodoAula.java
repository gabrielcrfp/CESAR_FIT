package br.cesarfit.aulas.domain;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Objeto de valor: intervalo de horário de uma aula. O término precisa ser depois do início. */
public record PeriodoAula(LocalTime inicio, LocalTime fim) {
    public static final int DURACAO_MINIMA = 15;
    public static final int DURACAO_MAXIMA = 240;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public PeriodoAula {
        if (inicio == null || fim == null) throw new RegraDeAulaViolada("Informe o horário de início e de término da aula");
        if (!inicio.isBefore(fim)) throw new RegraDeAulaViolada("O término da aula deve ser depois do início");
        long minutos = Duration.between(inicio, fim).toMinutes();
        if (minutos < DURACAO_MINIMA || minutos > DURACAO_MAXIMA) {
            throw new RegraDeAulaViolada("A aula deve durar entre " + DURACAO_MINIMA + " minutos e 4 horas");
        }
    }

    /** Dois períodos se sobrepõem quando um começa antes do outro terminar. Aulas em sequência não se sobrepõem. */
    public boolean sobrepoe(PeriodoAula outro) {
        return inicio.isBefore(outro.fim) && outro.inicio.isBefore(fim);
    }

    public long minutos() {
        return Duration.between(inicio, fim).toMinutes();
    }

    @Override
    public String toString() {
        return HORA.format(inicio) + "–" + HORA.format(fim);
    }
}
