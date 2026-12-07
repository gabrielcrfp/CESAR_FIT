package br.cesarfit.acesso.domain;

/**
 * Senha escolhida pela pessoa: de 6 a 64 caracteres, com pelo menos uma letra e um número,
 * digitada duas vezes iguais. Só existe em memória; o que se grava é a versão cifrada.
 */
public record NovaSenha(String valor) {
    public NovaSenha {
        if (valor == null || valor.length() < 6 || valor.length() > 64) {
            throw new RegraDeAcessoViolada("A senha precisa ter de 6 a 64 caracteres");
        }
        if (!valor.matches(".*\\p{L}.*") || !valor.matches(".*\\d.*")) {
            throw new RegraDeAcessoViolada("A senha precisa ter pelo menos uma letra e um número");
        }
    }

    public static NovaSenha confirmada(String senha, String confirmacao) {
        NovaSenha nova = new NovaSenha(senha);
        if (!nova.valor.equals(confirmacao)) throw new RegraDeAcessoViolada("A confirmação não confere com a senha");
        return nova;
    }

    @Override
    public String toString() {
        return "NovaSenha[***]";
    }
}
