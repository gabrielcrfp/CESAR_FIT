package br.cesarfit.avaliacao.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class MedidaEmbeddable {
    @Column(name = "medida", nullable = false)
    String nome;
    @Column(name = "unidade", nullable = false, length = 50)
    String unidade;

    protected MedidaEmbeddable() {
    }

    MedidaEmbeddable(String nome, String unidade) {
        this.nome = nome;
        this.unidade = unidade;
    }
}
