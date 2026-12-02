package br.cesarfit.financeiro.domain;

import java.time.LocalDate;

/** Registro de uma troca de plano de cobrança: quando, de qual plano e para qual. */
public record TrocaDePlano(LocalDate data, Long planoAnteriorId, Long planoNovoId) {
}
