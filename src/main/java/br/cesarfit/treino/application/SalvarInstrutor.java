package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

/** Cadastra ou altera um instrutor. O CREF não pode se repetir. */
public class SalvarInstrutor {
    private final Transacao transacao;
    private final InstrutorRepository instrutores;

    public SalvarInstrutor(Transacao transacao, InstrutorRepository instrutores) {
        this.transacao = transacao;
        this.instrutores = instrutores;
    }

    /** @param id nulo para cadastrar */
    public Instrutor executar(Long id, InstrutorComando c) {
        return transacao.executar(() -> {
            Instrutor instrutor;
            if (id == null) {
                instrutor = Instrutor.cadastrar(c.nome(), c.cref(), c.especialidade(), c.telefone(), c.situacao());
            } else {
                instrutor = instrutores.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Instrutor não encontrado"));
                instrutor.alterar(c.nome(), c.cref(), c.especialidade(), c.telefone(), c.situacao());
            }
            boolean repetido = instrutores.todos().stream()
                    .anyMatch(outro -> !outro.id().equals(id) && instrutor.cref().equals(outro.cref()));
            if (repetido) throw new RegraDeTreinoViolada("CREF já cadastrado");
            return instrutores.salvar(instrutor);
        });
    }
}
