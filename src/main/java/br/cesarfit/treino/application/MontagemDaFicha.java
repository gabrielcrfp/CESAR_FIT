package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDate;
import java.util.*;

/** Carrega as referências do comando (instrutor e exercícios) e monta os dados para o agregado. */
class MontagemDaFicha {
    private final ExercicioRepository exercicios;
    private final InstrutorRepository instrutores;
    private final AlunosDoTreino alunos;

    MontagemDaFicha(ExercicioRepository exercicios, InstrutorRepository instrutores, AlunosDoTreino alunos) {
        this.exercicios = exercicios;
        this.instrutores = instrutores;
        this.alunos = alunos;
    }

    AlunosDoTreino.Aluno aluno(Long alunoId) {
        if (alunoId == null) throw new RegraDeTreinoViolada("Selecione o aluno");
        return alunos.porId(alunoId).orElseThrow(() -> new RegraDeTreinoViolada("Aluno não encontrado"));
    }

    DadosDaFicha dados(FichaComando c) {
        Instrutor instrutor = c.instrutorId() == null ? null
                : instrutores.porId(c.instrutorId()).orElseThrow(() -> new RegraDeTreinoViolada("Instrutor inválido"));
        Map<Long, Exercicio> carregados = new HashMap<>();
        List<ItemPrescrito> itens = new ArrayList<>();
        for (FichaComando.Item item : c.itens()) {
            Exercicio exercicio = carregados.computeIfAbsent(item.exercicioId(), id -> exercicios.porId(id)
                    .orElseThrow(() -> new RegraDeTreinoViolada("A seleção de exercícios da ficha é inválida")));
            itens.add(ItemPrescrito.criar(exercicio, item.divisao(), item.series(), item.repeticoes(),
                    item.descanso(), item.carga(), item.observacao()));
        }
        Vigencia vigencia = Vigencia.definir(c.inicio(), c.duracao(), c.validade(), LocalDate.now());
        return new DadosDaFicha(c.titulo(), instrutor, c.objetivo(), c.observacoes(), vigencia, itens, carregados,
                c.justificativaNivel());
    }
}
