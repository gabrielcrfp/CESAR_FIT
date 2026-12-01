package br.cesarfit.avaliacao.domain;

/** Grandeza avaliada, com nome e unidade. */
public record Medida(String nome, String unidade) {
    public Medida {
        if (nome == null || nome.isBlank()) throw new ErroDeNegocio("Medida é obrigatória");
        if (unidade == null || unidade.isBlank()) throw new ErroDeNegocio("Unidade da medida é obrigatória");
        nome = nome.strip();
        unidade = unidade.strip();
        if (nome.length() > 255) throw new ErroDeNegocio("O nome da medida deve ter até 255 caracteres");
        if (unidade.length() > 50) throw new ErroDeNegocio("A unidade da medida deve ter até 50 caracteres");
    }

    /** As regras comparam medidas pelo nome, sem diferenciar maiúsculas. */
    public boolean temNome(String outro) {
        return outro != null && nome.equalsIgnoreCase(outro.strip());
    }
}
