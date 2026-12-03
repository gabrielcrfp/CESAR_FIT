package br.cesarfit.financeiro.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;

@Embeddable
public class TrocaDePlanoEmbeddable {
    @Column(nullable = false)
    public LocalDate data;
    @Column(name = "plano_anterior_id")
    public Long planoAnteriorId;
    @Column(name = "plano_novo_id", nullable = false)
    public Long planoNovoId;
}
