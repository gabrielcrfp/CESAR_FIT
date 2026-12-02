package br.cesarfit.treino.domain;

/** Um exercício dentro da ficha, com seus parâmetros. Objeto de valor. */
public record ItemPrescrito(Long exercicioId, Divisao divisao, int series, Repeticoes repeticoes,
        int descansoSegundos, Double carga, String observacao) {
    public static final int MAXIMO_OBSERVACAO = 200;

    /** Cria o item validando os parâmetros informados como texto. */
    public static ItemPrescrito criar(Exercicio exercicio, String divisao, String series, String repeticoes,
            String descanso, String carga, String observacao) {
        String nome = exercicio.nome();
        Repeticoes faixa;
        try {
            faixa = Repeticoes.de(repeticoes);
        } catch (RegraDeTreinoViolada e) {
            throw new RegraDeTreinoViolada(e.getMessage() + " em " + nome);
        }
        String obs = Texto.limpo(observacao);
        if (obs.length() > MAXIMO_OBSERVACAO) {
            throw new RegraDeTreinoViolada("A observação de " + nome + " deve ter até 200 caracteres");
        }
        return new ItemPrescrito(exercicio.id(), Divisao.de(divisao),
                inteiro(series, 1, 20, "Informe as séries de " + nome + " (1 a 20)"), faixa,
                inteiro(descanso, 0, 600, "Informe o descanso de " + nome + " (0 a 600 s)"),
                carga(carga, nome), obs.isEmpty() ? null : obs);
    }

    private static int inteiro(String texto, int minimo, int maximo, String mensagem) {
        try {
            int valor = Integer.parseInt(Texto.limpo(texto));
            if (valor >= minimo && valor <= maximo) return valor;
        } catch (NumberFormatException ignorado) {
        }
        throw new RegraDeTreinoViolada(mensagem);
    }

    private static Double carga(String texto, String nome) {
        String valor = Texto.limpo(texto).replace(',', '.');
        if (valor.isEmpty()) return null;
        try {
            double carga = Double.parseDouble(valor);
            if (Double.isFinite(carga) && carga >= 0 && carga <= 1000) return carga;
        } catch (NumberFormatException ignorado) {
        }
        throw new RegraDeTreinoViolada("A carga de " + nome + " deve ser um número entre 0 e 1000 kg");
    }
}
