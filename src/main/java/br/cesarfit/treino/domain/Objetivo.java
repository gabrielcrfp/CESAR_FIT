package br.cesarfit.treino.domain;

import java.util.Optional;

public enum Objetivo {
    HIPERTROFIA("Hipertrofia"), EMAGRECIMENTO("Emagrecimento"), CONDICIONAMENTO("Condicionamento"),
    FORCA("Força"), RESISTENCIA("Resistência muscular"), SAUDE("Saúde e mobilidade");

    private final String rotulo;

    Objetivo(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }

    public static Optional<Objetivo> de(String texto) {
        for (Objetivo objetivo : values()) {
            if (objetivo.rotulo.equals(Texto.limpo(texto))) return Optional.of(objetivo);
        }
        return Optional.empty();
    }
}
