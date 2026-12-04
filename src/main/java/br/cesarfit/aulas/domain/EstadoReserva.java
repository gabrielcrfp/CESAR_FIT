package br.cesarfit.aulas.domain;

public enum EstadoReserva {
    /** Ocupa uma vaga da aula. */
    CONFIRMADA,
    /** Aguarda uma vaga, por ordem de chegada. */
    FILA,
    /** Cancelada pelo aluno ou junto com a aula. Fica no histórico. */
    CANCELADA;

    public boolean ativa() {
        return this != CANCELADA;
    }
}
