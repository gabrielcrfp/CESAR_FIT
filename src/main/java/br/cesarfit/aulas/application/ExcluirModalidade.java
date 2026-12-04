package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;

/** Exclui uma modalidade que ainda não foi usada em nenhuma aula. */
public class ExcluirModalidade {
    private final Transacao transacao;
    private final ModalidadeRepository modalidades;
    private final AulaRepository aulas;

    public ExcluirModalidade(Transacao transacao, ModalidadeRepository modalidades, AulaRepository aulas) {
        this.transacao = transacao;
        this.modalidades = modalidades;
        this.aulas = aulas;
    }

    public void executar(Long id) {
        transacao.executar(() -> {
            Modalidade modalidade = modalidades.porId(id)
                    .orElseThrow(() -> new RegraDeAulaViolada("Modalidade não encontrada"));
            if (aulas.todas().stream().anyMatch(a -> id.equals(a.modalidadeId()))) {
                throw new RegraDeAulaViolada("A modalidade " + modalidade.nome()
                        + " já tem aulas agendadas e não pode ser excluída");
            }
            modalidades.excluir(id);
            return null;
        });
    }
}
