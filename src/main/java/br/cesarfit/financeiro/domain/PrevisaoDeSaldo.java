package br.cesarfit.financeiro.domain;

/** Quanto a mensalidade vale numa data: principal, multa, juros e o total a pagar. */
public record PrevisaoDeSaldo(long diasDeAtraso, Dinheiro principal, Dinheiro multa, Dinheiro juros,
        Dinheiro total) {
}
