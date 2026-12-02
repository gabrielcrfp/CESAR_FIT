package br.cesarfit.treino.domain;

import java.util.Optional;

/** Nível de experiência, usado para o aluno e para o exercício. */
public enum Nivel {
    INICIANTE("Iniciante"), INTERMEDIARIO("Intermediário"), AVANCADO("Avançado");

    private final String rotulo;

    Nivel(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }

    public static Optional<Nivel> de(String texto) {
        String normalizado = Texto.normalizar(texto);
        for (Nivel nivel : values()) {
            if (Texto.normalizar(nivel.rotulo).equals(normalizado)) return Optional.of(nivel);
        }
        return Optional.empty();
    }

    /** Um aluno deste nível pode fazer um exercício do nível informado? */
    public boolean comporta(Nivel exigido) {
        return exigido != null && exigido.ordinal() <= ordinal();
    }
}
