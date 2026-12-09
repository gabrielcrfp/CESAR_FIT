package br.cesarfit.treino.application;

import java.util.List;

/** O que o aluno envia ao concluir o treino: a divisão, os exercícios feitos (com a carga usada) e uma observação. */
public record RegistroDeTreinoComando(String divisao, List<Item> itens, String observacao) {
    public record Item(Long exercicioId, Double carga) {}
}
