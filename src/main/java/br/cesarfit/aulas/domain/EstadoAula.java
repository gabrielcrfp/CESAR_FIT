package br.cesarfit.aulas.domain;

public enum EstadoAula {
    /** Aceita reservas até o horário de início. */
    ABERTA,
    /** Cancelada pela academia: todas as reservas ativas foram canceladas junto. */
    CANCELADA
}
