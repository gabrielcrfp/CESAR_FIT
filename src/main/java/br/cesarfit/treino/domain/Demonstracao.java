package br.cesarfit.treino.domain;

/**
 * Animação ou imagem que mostra como o exercício é executado. Aceita três origens:
 * o catálogo inicial (/exercicios/...), um arquivo enviado pela tela (/midias/exercicios/...)
 * ou um link http(s) colado pelo professor.
 */
public record Demonstracao(String caminho) {
    private static final String CATALOGO = "/exercicios/[a-z0-9-]+\\.(gif|png|jpe?g|webp)";
    private static final String ENVIADA = "/midias/exercicios/[a-f0-9-]+\\.(gif|png|jpe?g|webp)";
    private static final String LINK = "https?://[^\\s\"'<>]+";

    public Demonstracao {
        caminho = caminho == null ? null : caminho.trim();
        if (caminho == null || caminho.length() > 500
                || !(caminho.matches(CATALOGO) || caminho.matches(ENVIADA) || caminho.matches(LINK))) {
            throw new RegraDeTreinoViolada("Demonstração inválida: envie uma imagem ou cole um link http(s)");
        }
    }

    /** Lê o valor informado; ausente ou vazio vira null (exercício sem demonstração). */
    public static Demonstracao de(String caminho) {
        return caminho == null || caminho.isBlank() ? null : new Demonstracao(caminho);
    }

    public boolean doCatalogo() {
        return caminho.startsWith("/exercicios/");
    }
}
