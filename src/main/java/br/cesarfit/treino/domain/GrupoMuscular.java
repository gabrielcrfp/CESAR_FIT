package br.cesarfit.treino.domain;

import java.util.Optional;

public enum GrupoMuscular {
    PEITORAL("Peitoral"), COSTAS("Costas"), OMBROS("Ombros"), BICEPS("Bíceps"), TRICEPS("Tríceps"),
    ANTEBRACO("Antebraço"), ABDOMEN("Abdômen"), QUADRICEPS("Quadríceps"), POSTERIORES("Posteriores de coxa"),
    GLUTEOS("Glúteos"), PANTURRILHA("Panturrilha"), CORPO_INTEIRO("Corpo inteiro"), CARDIO("Cardio");

    private final String rotulo;

    GrupoMuscular(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }

    public static Optional<GrupoMuscular> de(String texto) {
        for (GrupoMuscular grupo : values()) {
            if (grupo.rotulo.equals(Texto.limpo(texto))) return Optional.of(grupo);
        }
        return Optional.empty();
    }
}
