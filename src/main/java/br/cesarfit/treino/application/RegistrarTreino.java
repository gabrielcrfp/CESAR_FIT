package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDateTime;
import java.util.List;

/** O aluno registra o treino do dia a partir da sua ficha vigente. */
public class RegistrarTreino {
    private final Transacao transacao;
    private final FichaRepository fichas;
    private final ExecucaoDeTreinoRepository execucoes;

    public RegistrarTreino(Transacao transacao, FichaRepository fichas, ExecucaoDeTreinoRepository execucoes) {
        this.transacao = transacao;
        this.fichas = fichas;
        this.execucoes = execucoes;
    }

    public ExecucaoDeTreino executar(Long alunoId, RegistroDeTreinoComando c) {
        return transacao.executar(() -> {
            // O aluno pode ter mais de uma ficha vigente: vale a que tem a divisão escolhida.
            Divisao divisao = Divisao.de(c.divisao());
            List<Ficha> vigentes = fichas.doAluno(alunoId).stream().filter(Ficha::vigente).toList();
            Ficha vigente = vigentes.stream().filter(f -> f.divisoes().contains(divisao)).findFirst()
                    .orElse(vigentes.isEmpty() ? null : vigentes.get(0));
            List<CargaRealizada> feitos = c.itens() == null ? List.of()
                    : c.itens().stream().map(i -> new CargaRealizada(i.exercicioId(), i.carga())).toList();
            ExecucaoDeTreino execucao = ExecucaoDeTreino.registrar(vigente, alunoId, c.divisao(), feitos, c.observacao(),
                    execucoes.doAluno(alunoId), LocalDateTime.now());
            return execucoes.salvar(execucao);
        });
    }
}
