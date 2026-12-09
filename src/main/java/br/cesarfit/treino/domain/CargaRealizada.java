package br.cesarfit.treino.domain;

/** Um exercício feito no treino, com a carga que o aluno usou (opcional, de 0 a 1000 kg). Objeto de valor. */
public record CargaRealizada(Long exercicioId, Double carga) {
    public CargaRealizada {
        if (exercicioId == null) throw new RegraDeTreinoViolada("Exercício não informado");
        if (carga != null && (carga.isNaN() || carga < 0 || carga > 1000)) {
            throw new RegraDeTreinoViolada("A carga usada deve ficar entre 0 e 1000 kg");
        }
    }
}
