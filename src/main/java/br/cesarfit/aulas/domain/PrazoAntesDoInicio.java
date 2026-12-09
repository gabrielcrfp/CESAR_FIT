package br.cesarfit.aulas.domain;

import java.time.LocalDateTime;

/**
 * Política padrão de cancelamento: vaga confirmada só até N minutos antes do início
 * (para dar tempo de chamar a fila); quem está na fila pode sair até a aula começar.
 */
public class PrazoAntesDoInicio implements PoliticaDeCancelamento {
    public static final PrazoAntesDoInicio PADRAO = new PrazoAntesDoInicio(30);

    private final int minutos;

    public PrazoAntesDoInicio(int minutos) {
        this.minutos = minutos;
    }

    @Override
    public void validar(Aula aula, Reserva reserva, LocalDateTime agora) {
        if (!aula.temHorario()) return;
        if (aula.iniciada(agora)) throw new RegraDeAulaViolada("A aula já começou; a reserva não pode mais ser cancelada");
        if (reserva.estado() == EstadoReserva.CONFIRMADA && agora.isAfter(aula.inicio().minusMinutes(minutos))) {
            throw new RegraDeAulaViolada("A vaga confirmada só pode ser cancelada até " + minutos
                    + " minutos antes do início da aula");
        }
    }

    public int minutos() {
        return minutos;
    }
}
