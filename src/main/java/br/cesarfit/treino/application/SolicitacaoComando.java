package br.cesarfit.treino.application;

import java.util.List;

/** Pedido de ficha como o aluno montou na Minha área. */
public record SolicitacaoComando(Long instrutorId, String objetivo, String mensagem, List<Item> itens) {
    public record Item(Long exercicioId, String divisao) {}
}
