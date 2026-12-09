package br.cesarfit.treino.domain;

/** Repetições por série: um número (10) ou uma faixa (8-12). */
public record Repeticoes(int minimo, Integer maximo) {
    public Repeticoes {
        if (minimo < 1 || minimo > 999) throw new RegraDeTreinoViolada("Repetições devem ser maiores que zero");
        if (maximo != null && maximo <= minimo) {
            throw new RegraDeTreinoViolada("Na faixa de repetições, o segundo número deve ser maior");
        }
    }

    /** Aceita "10", "8-12" ou "8 a 12". */
    public static Repeticoes de(String texto) {
        String valor = Texto.limpo(texto).replaceAll("\\s+", "").replaceAll("(?i)a", "-");
        if (!valor.matches("[0-9]{1,3}(-[0-9]{1,3})?")) {
            throw new RegraDeTreinoViolada("Informe as repetições como número (10) ou faixa (8-12)");
        }
        String[] partes = valor.split("-");
        return new Repeticoes(Integer.parseInt(partes[0]), partes.length == 2 ? Integer.parseInt(partes[1]) : null);
    }

    @Override
    public String toString() {
        return maximo == null ? String.valueOf(minimo) : minimo + "-" + maximo;
    }
}
