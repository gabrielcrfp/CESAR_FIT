package br.cesarfit.financeiro.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
public class PagamentoMensalidadeEmbeddable {
    @Column(name = "data_pagamento", nullable = false)
    public LocalDate data;
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal valor;
    @Column(name = "abatido_encargos", nullable = false, precision = 10, scale = 2)
    public BigDecimal abatidoDeEncargos;
    @Column(name = "abatido_principal", nullable = false, precision = 10, scale = 2)
    public BigDecimal abatidoDoPrincipal;
    @Column(name = "saldo_apos", nullable = false, precision = 10, scale = 2)
    public BigDecimal saldoApos;
}
