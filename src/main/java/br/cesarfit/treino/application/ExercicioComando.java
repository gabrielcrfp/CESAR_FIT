package br.cesarfit.treino.application;

/** @param demonstracao caminho da imagem enviada ou link colado; vazio deixa o exercício sem demonstração */
public record ExercicioComando(String nome, String grupoMuscular, Long equipamentoId, String detalhes,
        String demonstracao) {
    public ExercicioComando(String nome, String grupoMuscular, Long equipamentoId, String detalhes) {
        this(nome, grupoMuscular, equipamentoId, detalhes, null);
    }
}
