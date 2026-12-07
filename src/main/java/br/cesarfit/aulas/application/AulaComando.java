package br.cesarfit.aulas.application;

import java.time.LocalDate;
import java.time.LocalTime;

public record AulaComando(String nome, Long modalidadeId, Long salaId, Long instrutorId, LocalDate data,
        LocalTime inicio, LocalTime fim, String capacidade) {}
