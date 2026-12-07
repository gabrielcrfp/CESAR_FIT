package br.cesarfit.aulas.domain;

public enum EstadoAula {
    /** Aceita reservas até o início e check-in até a chamada ser fechada. */
    ABERTA,
    /** Cancelada pela academia: as reservas ativas são canceladas junto. */
    CANCELADA,
    /** Chamada fechada: quem tinha vaga e não fez check-in ficou com falta. */
    REALIZADA
}
