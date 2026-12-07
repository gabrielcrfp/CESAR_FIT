package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;

/** Cadastra ou altera um exercício do catálogo. O nome não pode se repetir. */
public class SalvarExercicio {
    private final Transacao transacao;
    private final ExercicioRepository exercicios;
    private final EquipamentosDoTreino equipamentos;

    public SalvarExercicio(Transacao transacao, ExercicioRepository exercicios, EquipamentosDoTreino equipamentos) {
        this.transacao = transacao;
        this.exercicios = exercicios;
        this.equipamentos = equipamentos;
    }

    /** @param id nulo para cadastrar */
    public Exercicio executar(Long id, ExercicioComando c) {
        return transacao.executar(() -> {
            if (c.equipamentoId() != null && !equipamentos.existe(c.equipamentoId())) {
                throw new RegraDeTreinoViolada("Equipamento inválido");
            }
            Exercicio exercicio;
            if (id == null) {
                exercicio = Exercicio.cadastrar(c.nome(), c.grupoMuscular(), c.equipamentoId(), c.detalhes());
            } else {
                exercicio = exercicios.porId(id).orElseThrow(() -> new RegraDeTreinoViolada("Exercício não encontrado"));
                exercicio.alterar(c.nome(), c.grupoMuscular(), c.equipamentoId(), c.detalhes());
            }
            exercicio.demonstrarCom(Demonstracao.de(c.demonstracao()));
            boolean repetido = exercicios.todos().stream()
                    .anyMatch(outro -> !outro.id().equals(id) && outro.temMesmoNomeQue(exercicio));
            if (repetido) throw new RegraDeTreinoViolada("Já existe um exercício com esse nome");
            return exercicios.salvar(exercicio);
        });
    }
}
