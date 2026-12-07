package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;
import java.util.Optional;

/** O aluno cancela a reserva. Se era uma vaga confirmada, o primeiro da fila fica com ela. */
public class CancelarReserva {
    private final Transacao transacao;
    private final AulaRepository aulas;
    private final Relogio relogio;

    public CancelarReserva(Transacao transacao, AulaRepository aulas, Relogio relogio) {
        this.transacao = transacao;
        this.aulas = aulas;
        this.relogio = relogio;
    }

    public record Resultado(Reserva cancelada, Optional<Reserva> promovida, Aula aula) {}

    public Resultado executar(Long reservaId) {
        return transacao.executar(() -> {
            if (reservaId == null) throw new RegraDeAulaViolada("Selecione a reserva");
            Aula aula = aulas.daReserva(reservaId).orElseThrow(() -> new RegraDeAulaViolada("Reserva não encontrada"));
            Optional<Reserva> promovida = aula.cancelarReserva(reservaId, relogio.agora());
            Aula salva = aulas.salvar(aula);
            Reserva cancelada = salva.reservas().stream().filter(r -> reservaId.equals(r.id())).findFirst().orElseThrow();
            return new Resultado(cancelada, promovida, salva);
        });
    }
}
