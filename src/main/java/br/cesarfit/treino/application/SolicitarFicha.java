package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** O aluno monta o próprio treino e envia para o professor aprovar. */
public class SolicitarFicha {
    private final Transacao transacao;
    private final SolicitacaoDeFichaRepository solicitacoes;
    private final InstrutorRepository instrutores;
    private final ExercicioRepository exercicios;
    private final AlunosDoTreino alunos;

    public SolicitarFicha(Transacao transacao, SolicitacaoDeFichaRepository solicitacoes, InstrutorRepository instrutores,
            ExercicioRepository exercicios, AlunosDoTreino alunos) {
        this.transacao = transacao;
        this.solicitacoes = solicitacoes;
        this.instrutores = instrutores;
        this.exercicios = exercicios;
        this.alunos = alunos;
    }

    public SolicitacaoDeFicha executar(Long alunoId, SolicitacaoComando c) {
        return transacao.executar(() -> {
            AlunosDoTreino.Aluno aluno = alunos.porId(alunoId)
                    .orElseThrow(() -> new RegraDeTreinoViolada("Aluno não encontrado"));
            Instrutor instrutor = c.instrutorId() == null ? null : instrutores.porId(c.instrutorId())
                    .orElseThrow(() -> new RegraDeTreinoViolada("Professor não encontrado"));
            List<ExercicioSolicitado> escolhidos = new ArrayList<>();
            for (SolicitacaoComando.Item item : c.itens() == null ? List.<SolicitacaoComando.Item>of() : c.itens()) {
                if (item.exercicioId() == null || exercicios.porId(item.exercicioId()).isEmpty()) {
                    throw new RegraDeTreinoViolada("A seleção de exercícios é inválida");
                }
                escolhidos.add(new ExercicioSolicitado(item.exercicioId(), Divisao.de(item.divisao())));
            }
            SolicitacaoDeFicha nova = SolicitacaoDeFicha.solicitar(aluno.id(), aluno.ativo(), instrutor, c.objetivo(),
                    escolhidos, c.mensagem(), solicitacoes.doAluno(aluno.id()), LocalDateTime.now());
            return solicitacoes.salvar(nova);
        });
    }
}
