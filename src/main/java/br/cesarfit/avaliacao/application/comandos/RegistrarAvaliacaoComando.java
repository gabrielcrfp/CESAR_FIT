package br.cesarfit.avaliacao.application.comandos;

import java.time.LocalDate;

public record RegistrarAvaliacaoComando(Long alunoId, String medida, String unidade, Double valor, LocalDate data) {
}
