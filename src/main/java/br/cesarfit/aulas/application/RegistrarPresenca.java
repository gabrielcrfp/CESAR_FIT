package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;

/** Check-in: registra que o aluno com vaga confirmada compareceu à aula. */
public class RegistrarPresenca {
    private final Transacao transacao;
    private final AulaRepository aulas;
    private final Relogio relogio;

    public RegistrarPresenca(Transacao transacao, AulaRepository aulas, Relogio relogio) {
        this.transacao = transacao;
        this.aulas = aulas;
        this.relogio = relogio;
    }

    public record Resultado(Reserva reserva, Aula aula) {}

    public Resultado executar(Long reservaId) {
        return transacao.executar(() -> {
            if (reservaId == null) throw new RegraDeAulaViolada("Selecione a reserva");
            Aula aula = aulas.daReserva(reservaId).orElseThrow(() -> new RegraDeAulaViolada("Reserva não encontrada"));
            Reserva reserva = aula.registrarPresenca(reservaId, relogio.agora());
            return new Resultado(reserva, aulas.salvar(aula));
        });
    }
}
