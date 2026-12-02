package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

/** Prescreve uma ficha nova; a ficha vigente anterior do aluno passa a ser substituída. Também usado para renovar. */
public class CriarFicha {
    private final Transacao transacao;
    private final FichaRepository fichas;
    private final MontagemDaFicha montagem;

    public CriarFicha(Transacao transacao, FichaRepository fichas, ExercicioRepository exercicios,
            InstrutorRepository instrutores, AlunosDoTreino alunos) {
        this.transacao = transacao;
        this.fichas = fichas;
        this.montagem = new MontagemDaFicha(exercicios, instrutores, alunos);
    }

    public Ficha executar(FichaComando c) {
        return transacao.executar(() -> {
            AlunosDoTreino.Aluno aluno = montagem.aluno(c.alunoId());
            Ficha nova = Ficha.prescrever(aluno.id(), aluno.nivel(), aluno.ativo(), montagem.dados(c));
            for (Ficha anterior : fichas.doAluno(aluno.id())) {
                if (anterior.vigente()) {
                    anterior.substituir();
                    fichas.salvar(anterior);
                }
            }
            return fichas.salvar(nova);
        });
    }
}
