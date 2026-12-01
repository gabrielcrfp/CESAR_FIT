package br.cesarfit.avaliacao.domain;

/** Percentual de avanço de uma meta, arredondado para inteiro. */
public record Progresso(double percentual) {
    public static final Progresso ZERO = new Progresso(0);

    public Progresso {
        if (!Double.isFinite(percentual)) throw new ErroDeNegocio("Progresso inválido");
        percentual = Math.round(percentual);
    }

    public EstadoMeta estado() {
        return percentual >= 100 ? EstadoMeta.ATINGIDA : EstadoMeta.ATIVA;
    }
}
