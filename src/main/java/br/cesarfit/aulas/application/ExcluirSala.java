package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;

/** Exclui uma sala que ainda não foi usada em nenhuma aula. */
public class ExcluirSala {
    private final Transacao transacao;
    private final SalaRepository salas;
    private final AulaRepository aulas;

    public ExcluirSala(Transacao transacao, SalaRepository salas, AulaRepository aulas) {
        this.transacao = transacao;
        this.salas = salas;
        this.aulas = aulas;
    }

    public void executar(Long id) {
        transacao.executar(() -> {
            Sala sala = salas.porId(id).orElseThrow(() -> new RegraDeAulaViolada("Sala não encontrada"));
            if (aulas.todas().stream().anyMatch(a -> id.equals(a.salaId()))) {
                throw new RegraDeAulaViolada("A sala " + sala.nome() + " já tem aulas agendadas e não pode ser excluída");
            }
            salas.excluir(id);
            return null;
        });
    }
}
