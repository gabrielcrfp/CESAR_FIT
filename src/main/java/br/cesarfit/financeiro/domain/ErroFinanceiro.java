package br.cesarfit.financeiro.domain;

/** Violação de uma regra de negócio do contexto financeiro. */
public class ErroFinanceiro extends RuntimeException {
    public ErroFinanceiro(String mensagem) {
        super(mensagem);
    }
}
