package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;
import java.util.List;

/**
 * Fecha a chamada da aula: quem tinha vaga e não fez check-in fica com falta,
 * e os ouvintes da aula são avisados (padrão Observer).
 */
public class FecharChamada {
    private final Transacao transacao;
    private final AulaRepository aulas;
    private final Relogio relogio;
    private final List<OuvinteDaAula> ouvintes;

    public FecharChamada(Transacao transacao, AulaRepository aulas, Relogio relogio, List<OuvinteDaAula> ouvintes) {
        this.transacao = transacao;
        this.aulas = aulas;
        this.relogio = relogio;
        this.ouvintes = List.copyOf(ouvintes);
    }

    public record Resultado(Aula aula, int presentes, int faltas) {}

    public Resultado executar(Long aulaId) {
        return transacao.executar(() -> {
            Aula aula = aulas.porId(aulaId).orElseThrow(() -> new RegraDeAulaViolada("Aula não encontrada"));
            aula.fecharChamada(relogio.agora());
            ouvintes.forEach(o -> o.chamadaFechada(aula));
            Aula salva = aulas.salvar(aula);
            return new Resultado(salva, salva.comEstado(EstadoReserva.PRESENTE).size(),
                    salva.comEstado(EstadoReserva.FALTA).size());
        });
    }
}
