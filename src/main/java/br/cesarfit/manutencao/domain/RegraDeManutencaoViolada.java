package br.cesarfit.manutencao.domain;

/** Erro de regra de negócio do contexto de Manutenção. */
public class RegraDeManutencaoViolada extends RuntimeException {
    public RegraDeManutencaoViolada(String mensagem) {
        super(mensagem);
    }
}
