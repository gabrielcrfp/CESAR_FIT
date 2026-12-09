package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDate;

/** Desfaz um registro de treino feito por engano (só no mesmo dia e só pelo próprio aluno). */
public class DesfazerRegistroDeTreino {
    private final Transacao transacao;
    private final ExecucaoDeTreinoRepository execucoes;

    public DesfazerRegistroDeTreino(Transacao transacao, ExecucaoDeTreinoRepository execucoes) {
        this.transacao = transacao;
        this.execucoes = execucoes;
    }

    public void executar(Long alunoId, Long execucaoId) {
        transacao.executar(() -> {
            ExecucaoDeTreino execucao = execucoes.porId(execucaoId)
                    .orElseThrow(() -> new RegraDeTreinoViolada("Registro de treino não encontrado"));
            execucao.garantirQuePodeSerDesfeita(alunoId, LocalDate.now());
            execucoes.excluir(execucaoId);
            return null;
        });
    }
}
