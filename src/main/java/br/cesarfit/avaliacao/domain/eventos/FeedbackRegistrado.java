package br.cesarfit.avaliacao.domain.eventos;

public record FeedbackRegistrado(Long avaliacaoId, Long feedbackId) implements EventoDominio {
}
