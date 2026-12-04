package br.cesarfit.aulas.domain;

import java.time.LocalDate;

/**
 * Dados para agendar ou alterar uma aula, já resolvidos pelo caso de uso
 * (a capacidade da sala vem da sala escolhida).
 */
public record DadosDaAula(String nome, Long modalidadeId, Long salaId, int capacidadeDaSala, Long instrutorId,
        LocalDate data, PeriodoAula periodo, int capacidade) {}
