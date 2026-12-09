package br.cesarfit.treino.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Período de validade da ficha. Sem validade quando a duração é indeterminada. */
public record Vigencia(LocalDate inicio, Duracao duracao, LocalDate validade) {
    public static final int MAXIMO_DIAS = 180;

    public static Vigencia definir(LocalDate inicio, String codigoDuracao, LocalDate validadeInformada, LocalDate hoje) {
        if (inicio == null) throw new RegraDeTreinoViolada("Informe a data de início da ficha");
        Duracao duracao = Duracao.de(codigoDuracao);
        if (duracao == Duracao.INDETERMINADA) return new Vigencia(inicio, duracao, null);
        LocalDate validade = duracao == Duracao.PERSONALIZADA ? validadeInformada : inicio.plusWeeks(duracao.semanas());
        if (validade == null) throw new RegraDeTreinoViolada("Informe a validade da ficha");
        if (!validade.isAfter(inicio)) throw new RegraDeTreinoViolada("A validade deve ser posterior ao início da ficha");
        if (ChronoUnit.DAYS.between(inicio, validade) > MAXIMO_DIAS) {
            throw new RegraDeTreinoViolada("A ficha pode valer no máximo " + MAXIMO_DIAS
                    + " dias; para mais tempo, use duração indeterminada");
        }
        if (validade.isBefore(hoje)) throw new RegraDeTreinoViolada("A validade da ficha não pode estar no passado");
        return new Vigencia(inicio, duracao, validade);
    }

    public boolean vencidaEm(LocalDate data) {
        return validade != null && validade.isBefore(data);
    }
}
