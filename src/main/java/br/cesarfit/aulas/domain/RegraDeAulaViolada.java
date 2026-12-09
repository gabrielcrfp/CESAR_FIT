package br.cesarfit.aulas.domain;

/** Violação de uma regra de negócio do contexto de Aulas. A mensagem é exibida na tela. */
public class RegraDeAulaViolada extends IllegalArgumentException {
    public RegraDeAulaViolada(String mensagem) {
        super(mensagem);
    }
}
