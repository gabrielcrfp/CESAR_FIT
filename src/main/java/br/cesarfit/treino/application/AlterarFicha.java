package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.util.Objects;

public class AlterarFicha {
    private final Transacao transacao;
    private final FichaRepository fichas;
    private final MontagemDaFicha montagem;

    public AlterarFicha(Transacao transacao, FichaRepository fichas, ExercicioRepository exercicios,
            InstrutorRepository instrutores, AlunosDoTreino alunos) {
        this.transacao = transacao;
        this.fichas = fichas;
        this.montagem = new MontagemDaFicha(exercicios, instrutores, alunos);
    }

    public Ficha executar(Long id, FichaComando c) {
        return transacao.executar(() -> {
            Ficha ficha = fichas.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Ficha não encontrada"));
            if (!Objects.equals(c.alunoId(), ficha.alunoId())) {
                throw new RegraDeTreinoViolada("Não é permitido alterar o aluno da ficha");
            }
            montagem.aluno(ficha.alunoId());
            ficha.alterar(montagem.dados(c));
            if (ficha.vigente()) ficha.garantirSemConflito(fichas.doAluno(ficha.alunoId()));
            return fichas.salvar(ficha);
        });
    }
}
