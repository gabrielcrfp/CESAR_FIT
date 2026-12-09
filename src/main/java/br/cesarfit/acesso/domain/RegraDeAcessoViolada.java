package br.cesarfit.acesso.domain;

/** Regra da conta de acesso não atendida; a mensagem é mostrada na tela. */
public class RegraDeAcessoViolada extends IllegalArgumentException {
    public RegraDeAcessoViolada(String mensagem) {
        super(mensagem);
    }
}
