package br.cesarfit.avaliacao.domain;

/** Violação de uma regra de negócio do contexto de avaliação. */
public class ErroDeNegocio extends RuntimeException {
    public ErroDeNegocio(String mensagem) {
        super(mensagem);
    }
}
