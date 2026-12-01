package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.eventos.EventoDominio;

/** Porta de publicação dos eventos de domínio. */
public interface PublicadorDeEventos {
    void publicar(EventoDominio evento);
}
