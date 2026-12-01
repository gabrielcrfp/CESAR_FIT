package br.cesarfit.avaliacao.infrastructure.eventos;

import br.cesarfit.avaliacao.application.PublicadorDeEventos;
import br.cesarfit.avaliacao.domain.eventos.EventoDominio;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SpringEventosPublisher implements PublicadorDeEventos {
    private final ApplicationEventPublisher publisher;

    public SpringEventosPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publicar(EventoDominio evento) {
        publisher.publishEvent(evento);
    }
}
