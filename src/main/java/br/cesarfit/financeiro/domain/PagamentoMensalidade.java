package br.cesarfit.financeiro.domain;

import java.time.LocalDate;

/** Objeto de valor: um pagamento e como ele foi distribuído entre encargos (multa e juros) e principal. */
public record PagamentoMensalidade(LocalDate data, Dinheiro valor, Dinheiro abatidoDeEncargos,
        Dinheiro abatidoDoPrincipal, Dinheiro saldoApos) {
}
