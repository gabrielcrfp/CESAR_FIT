package br.cesarfit.treino.domain;

import java.util.List;
import java.util.Map;

/** Conteúdo informado ao prescrever ou alterar uma ficha, já com as referências carregadas. */
public record DadosDaFicha(String titulo, Instrutor instrutor, String objetivo, String observacoes, Vigencia vigencia,
        List<ItemPrescrito> itens, Map<Long, Exercicio> exercicios, String justificativaNivel) {
}
