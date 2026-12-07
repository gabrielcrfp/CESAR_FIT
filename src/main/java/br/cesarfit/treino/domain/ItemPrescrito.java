package br.cesarfit.treino.domain;

/**
 * Um exercício dentro da ficha, com seus parâmetros. Objeto de valor.
 * Exercícios de Cardio são prescritos por duração (minutos), sem séries, repetições nem carga.
 */
public record ItemPrescrito(Long exercicioId, Divisao divisao, int series, Repeticoes repeticoes,
        int descansoSegundos, Double carga, String observacao, Integer duracaoMinutos) {
    public static final int MAXIMO_OBSERVACAO = 200;
    public static final int MAXIMO_MINUTOS = 180;

    public ItemPrescrito(Long exercicioId, Divisao divisao, int series, Repeticoes repeticoes,
            int descansoSegundos, Double carga, String observacao) {
        this(exercicioId, divisao, series, repeticoes, descansoSegundos, carga, observacao, null);
    }

    public boolean porDuracao() {
        return duracaoMinutos != null;
    }

    public static ItemPrescrito criar(Exercicio exercicio, String divisao, String series, String repeticoes,
            String descanso, String carga, String observacao) {
        return criar(exercicio, divisao, series, repeticoes, descanso, carga, observacao, null);
    }

    /** Cria o item validando os parâmetros informados como texto. */
    public static ItemPrescrito criar(Exercicio exercicio, String divisao, String series, String repeticoes,
            String descanso, String carga, String observacao, String duracao) {
        String nome = exercicio.nome();
        if (exercicio.grupo() == GrupoMuscular.CARDIO) {
            String obs = Texto.limpo(observacao);
            if (obs.length() > MAXIMO_OBSERVACAO) {
                throw new RegraDeTreinoViolada("A observação de " + nome + " deve ter até 200 caracteres");
            }
            int minutos = inteiro(duracao, 1, MAXIMO_MINUTOS, "Informe a duração de " + nome + " (1 a " + MAXIMO_MINUTOS + " min)");
            int pausa = Texto.vazio(descanso) ? 0 : inteiro(descanso, 0, 600, "Informe o descanso de " + nome + " (0 a 600 s)");
            return new ItemPrescrito(exercicio.id(), Divisao.de(divisao), 1, null, pausa, null,
                    obs.isEmpty() ? null : obs, minutos);
        }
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
