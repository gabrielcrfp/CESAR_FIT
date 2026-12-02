package br.cesarfit.treino.application;

import java.time.LocalDate;
import java.util.List;

public record FichaComando(Long alunoId, String titulo, Long instrutorId, String objetivo, String observacoes,
        LocalDate inicio, String duracao, LocalDate validade, List<Item> itens, String justificativaNivel) {

    /** Parâmetros de um exercício como foram informados. */
    public record Item(Long exercicioId, String divisao, String series, String repeticoes, String descanso,
            String carga, String observacao) {}
}
