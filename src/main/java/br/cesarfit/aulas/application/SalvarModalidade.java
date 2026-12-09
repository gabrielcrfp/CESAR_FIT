package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;

/** Cadastra ou altera uma modalidade. O nome não pode se repetir (ignorando maiúsculas e acentos). */
public class SalvarModalidade {
    private final Transacao transacao;
    private final ModalidadeRepository modalidades;

    public SalvarModalidade(Transacao transacao, ModalidadeRepository modalidades) {
        this.transacao = transacao;
        this.modalidades = modalidades;
    }

    public Modalidade executar(Long id, ModalidadeComando c) {
        return transacao.executar(() -> {
            Integer duracao = Numeros.inteiroOpcional(c.duracaoMinutos(), "A duração deve ser um número inteiro de minutos");
            boolean repetido = modalidades.todas().stream()
                    .anyMatch(m -> !m.id().equals(id) && m.mesmoNome(c.nome()));
            if (repetido) throw new RegraDeAulaViolada("Já existe uma modalidade com o nome " + Texto.limpo(c.nome()));
            Modalidade modalidade;
            if (id == null) {
                modalidade = Modalidade.cadastrar(c.nome(), c.descricao(), duracao);
            } else {
                modalidade = modalidades.porId(id).orElseThrow(() -> new RegraDeAulaViolada("Modalidade não encontrada"));
                modalidade.alterar(c.nome(), c.descricao(), duracao);
            }
            return modalidades.salvar(modalidade);
        });
    }
}
