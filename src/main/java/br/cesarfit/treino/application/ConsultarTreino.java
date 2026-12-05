package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDate;
import java.util.List;

/** Consultas do Treino: devolve os dados com as situações já calculadas pelo domínio. */
public class ConsultarTreino {
    public record FichaConsultada(Ficha ficha, boolean vencida) {}

    public record ExercicioConsultado(Exercicio exercicio, boolean equipamentoEmManutencao) {}

    private final FichaRepository fichas;
    private final ExercicioRepository exercicios;
    private final InstrutorRepository instrutores;
    private final EquipamentosDoTreino equipamentos;

    public ConsultarTreino(FichaRepository fichas, ExercicioRepository exercicios, InstrutorRepository instrutores,
            EquipamentosDoTreino equipamentos) {
        this.fichas = fichas;
        this.exercicios = exercicios;
        this.instrutores = instrutores;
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
        return fichas.todas().stream().map(ficha -> new FichaConsultada(ficha, ficha.vencidaEm(hoje))).toList();
    }
}
