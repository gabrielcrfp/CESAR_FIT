package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Consultas do Treino: devolve os dados com as situações já calculadas pelo domínio. */
public class ConsultarTreino {
    public record FichaConsultada(Ficha ficha, boolean vencida, Set<Long> exerciciosAcimaDoNivel) {}

    public record ExercicioConsultado(Exercicio exercicio, boolean equipamentoEmManutencao) {}

    private final FichaRepository fichas;
    private final ExercicioRepository exercicios;
    private final InstrutorRepository instrutores;
    private final AlunosDoTreino alunos;
    private final EquipamentosDoTreino equipamentos;

    public ConsultarTreino(FichaRepository fichas, ExercicioRepository exercicios, InstrutorRepository instrutores,
            AlunosDoTreino alunos, EquipamentosDoTreino equipamentos) {
        this.fichas = fichas;
        this.exercicios = exercicios;
        this.instrutores = instrutores;
        this.alunos = alunos;
        this.equipamentos = equipamentos;
    }

    public List<ExercicioConsultado> exercicios() {
        return exercicios.todos().stream()
                .map(e -> new ExercicioConsultado(e, equipamentos.emManutencao(e.equipamentoId()))).toList();
    }

    public List<Instrutor> instrutores() {
        return instrutores.todos();
    }

    public List<FichaConsultada> fichas() {
        LocalDate hoje = LocalDate.now();
        Map<Long, Exercicio> catalogo = exercicios.todos().stream()
                .collect(Collectors.toMap(Exercicio::id, Function.identity()));
        Map<Long, Nivel> niveis = new HashMap<>();
        return fichas.todas().stream().map(ficha -> {
            Nivel nivelAluno = niveis.computeIfAbsent(ficha.alunoId(),
                    id -> alunos.porId(id).map(AlunosDoTreino.Aluno::nivel).orElse(Nivel.INICIANTE));
            Set<Long> acima = new LinkedHashSet<>();
            for (ItemPrescrito item : ficha.itens()) {
                Exercicio exercicio = catalogo.get(item.exercicioId());
                if (exercicio != null && !nivelAluno.comporta(exercicio.nivel())) acima.add(exercicio.id());
            }
            return new FichaConsultada(ficha, ficha.vencidaEm(hoje), acima);
        }).toList();
    }
}
