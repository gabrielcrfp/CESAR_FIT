package br.cesarfit.aulas.domain;

/**
 * Padrão State: cada estado da reserva decide para onde ela pode ir.
 * Uma transição que não faz sentido (sair da fila para "presente", cancelar quem já teve presença...)
 * é recusada pelo próprio estado, com a mensagem de negócio.
 */
public enum EstadoReserva {
    /** Ocupa uma vaga da aula. */
    CONFIRMADA {
        @Override EstadoReserva aoCancelar() { return CANCELADA; }
        @Override EstadoReserva aoRegistrarPresenca() { return PRESENTE; }
        @Override EstadoReserva aoFecharChamada() { return FALTA; }
    },
    /** Aguarda uma vaga, por ordem de chegada. */
    FILA {
        @Override EstadoReserva aoConfirmar() { return CONFIRMADA; }
        @Override EstadoReserva aoCancelar() { return CANCELADA; }
        @Override EstadoReserva aoRegistrarPresenca() {
            throw new RegraDeAulaViolada("Quem está na fila de espera não tem vaga para registrar presença");
        }
        @Override EstadoReserva aoFecharChamada() { return CANCELADA; }
    },
    /** Compareceu à aula (check-in feito). */
    PRESENTE {
        @Override EstadoReserva aoCancelar() {
            throw new RegraDeAulaViolada("A presença já foi registrada; a reserva não pode ser cancelada");
        }
        @Override EstadoReserva aoRegistrarPresenca() {
            throw new RegraDeAulaViolada("A presença já foi registrada");
        }
        @Override EstadoReserva aoFecharChamada() { return PRESENTE; }
    },
    /** Tinha vaga confirmada e não compareceu: conta para o bloqueio por faltas. */
    FALTA {
        @Override EstadoReserva aoCancelar() {
            throw new RegraDeAulaViolada("A falta já foi registrada; a reserva não pode ser cancelada");
        }
        @Override EstadoReserva aoRegistrarPresenca() {
            throw new RegraDeAulaViolada("A chamada desta aula já foi fechada");
        }
        @Override EstadoReserva aoFecharChamada() { return FALTA; }
    },
    /** Cancelada pelo aluno, junto com a aula, ou fila que não chegou a ter vaga. Fica no histórico. */
    CANCELADA {
        @Override EstadoReserva aoCancelar() { throw new RegraDeAulaViolada("Esta reserva já está cancelada"); }
        @Override EstadoReserva aoRegistrarPresenca() { throw new RegraDeAulaViolada("Esta reserva foi cancelada"); }
        @Override EstadoReserva aoFecharChamada() { return CANCELADA; }
    };

    EstadoReserva aoConfirmar() {
        throw new IllegalStateException("Só uma reserva na fila pode ser confirmada");
    }

    abstract EstadoReserva aoCancelar();

    abstract EstadoReserva aoRegistrarPresenca();

    abstract EstadoReserva aoFecharChamada();

    /** Reserva que ainda vale para a aula: impede reserva duplicada e conta no choque de horário. */
    public boolean ativa() {
        return this == CONFIRMADA || this == FILA || this == PRESENTE;
    }

    /** Ocupa uma das vagas da aula. */
    public boolean ocupaVaga() {
        return this == CONFIRMADA || this == PRESENTE || this == FALTA;
    }
}
