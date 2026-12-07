package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.*;
import java.time.LocalDate;
import java.util.List;

/** Consultas do Treino: devolve os dados com as situações já calculadas pelo domínio. */
public class ConsultarTreino {
    /** {@code ultimoTreino}: último treino registrado pelo aluno da ficha (null se nunca registrou). */
    public record FichaConsultada(Ficha ficha, boolean vencida, LocalDate ultimoTreino) {}

    public record ExercicioConsultado(Exercicio exercicio, boolean equipamentoEmManutencao) {}

    private final FichaRepository fichas;
    private final ExercicioRepository exercicios;
    private final InstrutorRepository instrutores;
    private final EquipamentosDoTreino equipamentos;
    private final ExecucaoDeTreinoRepository execucoes;

    public ConsultarTreino(FichaRepository fichas, ExercicioRepository exercicios, InstrutorRepository instrutores,
            EquipamentosDoTreino equipamentos, ExecucaoDeTreinoRepository execucoes) {
        this.fichas = fichas;
        this.exercicios = exercicios;
        this.instrutores = instrutores;
        this.equipamentos = equipamentos;
        this.execucoes = execucoes;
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
        java.util.Map<Long, LocalDate> ultimos = new java.util.HashMap<>();
        return fichas.todas().stream().map(ficha -> new FichaConsultada(ficha, ficha.vencidaEm(hoje),
                ultimos.computeIfAbsent(ficha.alunoId(), aluno -> execucoes.doAluno(aluno).stream()
                        .map(ExecucaoDeTreino::data).max(LocalDate::compareTo).orElse(null)))).toList();
    }
}
