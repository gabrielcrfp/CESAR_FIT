package br.cesarfit.avaliacao.domain.eventos;

public record ProgressoRegistrado(Long metaId, double percentual) implements EventoDominio {
}
