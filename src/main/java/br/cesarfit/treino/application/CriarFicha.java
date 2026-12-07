package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.util.List;

/**
 * Prescreve uma ficha nova. O aluno pode ter várias fichas vigentes, uma por divisão: se outra vigente já tiver
 * alguma das mesmas divisões, ela só é substituída com a confirmação do comando; senão a ficha nova é recusada.
 * Também usado para renovar e para aprovar o pedido de treino do aluno.
 */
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
            Ficha nova = Ficha.prescrever(aluno.id(), aluno.ativo(), montagem.dados(c));
            List<Ficha> doAluno = fichas.doAluno(aluno.id());
            if (!c.substituir()) nova.garantirSemConflito(doAluno);
            for (Ficha anterior : nova.emConflitoCom(doAluno)) {
                anterior.substituir();
                fichas.salvar(anterior);
            }
            return fichas.salvar(nova);
        });
    }
}
