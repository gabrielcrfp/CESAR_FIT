package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;

/** A academia cancela a aula; as reservas ativas são canceladas junto. */
public class CancelarAula {
    private final Transacao transacao;
    private final AulaRepository aulas;
    private final Relogio relogio;

    public CancelarAula(Transacao transacao, AulaRepository aulas, Relogio relogio) {
        this.transacao = transacao;
        this.aulas = aulas;
        this.relogio = relogio;
    }

    /** Devolve a aula cancelada e quantas reservas ativas foram canceladas junto. */
    public record Resultado(Aula aula, int reservasCanceladas) {}

    public Resultado executar(Long aulaId) {
        return transacao.executar(() -> {
            Aula aula = aulas.porId(aulaId).orElseThrow(() -> new RegraDeAulaViolada("Aula não encontrada"));
            int ativas = (int) aula.reservas().stream().filter(Reserva::ativa).count();
            aula.cancelar(relogio.agora());
            return new Resultado(aulas.salvar(aula), ativas);
        });
    }
}
