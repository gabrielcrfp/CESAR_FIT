package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;
import java.util.List;

/** A academia cancela a aula e avisa os ouvintes (padrão Observer), que cancelam as reservas. */
public class CancelarAula {
    private final Transacao transacao;
    private final AulaRepository aulas;
    private final Relogio relogio;
    private final List<OuvinteDaAula> ouvintes;

    public CancelarAula(Transacao transacao, AulaRepository aulas, Relogio relogio, List<OuvinteDaAula> ouvintes) {
        this.transacao = transacao;
        this.aulas = aulas;
        this.relogio = relogio;
        this.ouvintes = List.copyOf(ouvintes);
    }

    /** Devolve a aula cancelada e quantas reservas ativas foram canceladas junto. */
    public record Resultado(Aula aula, int reservasCanceladas) {}

    public Resultado executar(Long aulaId) {
        return transacao.executar(() -> {
            Aula aula = aulas.porId(aulaId).orElseThrow(() -> new RegraDeAulaViolada("Aula não encontrada"));
            int ativas = (int) aula.reservas().stream()
                    .filter(r -> r.estado() == EstadoReserva.CONFIRMADA || r.estado() == EstadoReserva.FILA).count();
            aula.cancelar(relogio.agora());
            ouvintes.forEach(o -> o.aulaCancelada(aula));
            return new Resultado(aulas.salvar(aula), ativas);
        });
    }
}
