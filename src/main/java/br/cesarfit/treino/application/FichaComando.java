package br.cesarfit.treino.application;

import java.time.LocalDate;
import java.util.List;

public record FichaComando(Long alunoId, String titulo, Long instrutorId, String objetivo, String observacoes,
        LocalDate inicio, String duracao, LocalDate validade, List<Item> itens, boolean substituir) {

    /**
     * substituir: se o aluno já tiver ficha vigente com alguma das mesmas divisões, ela passa a substituída.
     * Sem essa confirmação, a ficha nova é recusada. Este construtor confirma a substituição.
     */
    public FichaComando(Long alunoId, String titulo, Long instrutorId, String objetivo, String observacoes,
            LocalDate inicio, String duracao, LocalDate validade, List<Item> itens) {
        this(alunoId, titulo, instrutorId, objetivo, observacoes, inicio, duracao, validade, itens, true);
    }

    /** Parâmetros de um exercício como foram informados. */
    public record Item(Long exercicioId, String divisao, String series, String repeticoes, String descanso,
            String carga, String observacao, String duracao) {
        /** Exercício de força (sem duração). */
        public Item(Long exercicioId, String divisao, String series, String repeticoes, String descanso,
                String carga, String observacao) {
            this(exercicioId, divisao, series, repeticoes, descanso, carga, observacao, null);
        }
    }
}
