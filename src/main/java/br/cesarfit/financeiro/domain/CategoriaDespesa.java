package br.cesarfit.financeiro.domain;

/** Categorias de despesa. Manutenção exige fornecedor (quem fez o serviço). */
public enum CategoriaDespesa {
    ALUGUEL("Aluguel"),
    ENERGIA("Energia"),
    AGUA("Água"),
    PESSOAL("Pessoal"),
    MANUTENCAO("Manutenção"),
    MARKETING("Marketing"),
    OUTROS("Outros");

    private final String nome;

    CategoriaDespesa(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }

    public boolean exigeFornecedor() {
        return this == MANUTENCAO;
    }

    public static CategoriaDespesa de(String valor) {
        if (valor == null || valor.isBlank()) throw new ErroFinanceiro("Selecione a categoria da despesa");
        String normalizado = java.text.Normalizer.normalize(valor.trim(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase();
        try {
            return valueOf(normalizado);
        } catch (IllegalArgumentException e) {
            throw new ErroFinanceiro("Categoria inválida: " + valor);
        }
    }
}
