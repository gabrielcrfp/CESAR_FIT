package br.cesarfit.avaliacao.domain;

/** Estratégia padrão. A direção (aumento ou redução) fica implícita na razão. */
public class ProgressoLinear implements CalculoProgresso {
    @Override
    public double calcular(double inicial, double alvo, double atual) {
        if (alvo == inicial) throw new ErroDeNegocio("Alvo igual ao inicial");
        return (atual - inicial) / (alvo - inicial) * 100.0;
    }
}
