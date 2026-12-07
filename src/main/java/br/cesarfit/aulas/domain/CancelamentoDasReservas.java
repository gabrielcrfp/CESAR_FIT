package br.cesarfit.aulas.domain;

/** Ouvinte: quando a academia cancela a aula, as reservas ativas (vagas e fila) são canceladas junto. */
public class CancelamentoDasReservas implements OuvinteDaAula {
    @Override
    public void aulaCancelada(Aula aula) {
        aula.cancelarReservasAtivas(Reserva.MOTIVO_AULA_CANCELADA);
    }
}
