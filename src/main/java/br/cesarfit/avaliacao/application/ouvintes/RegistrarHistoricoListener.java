package br.cesarfit.avaliacao.application.ouvintes;

import br.cesarfit.avaliacao.domain.eventos.EventoDominio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Observer: auditoria de todos os eventos de domínio. */
@Component
public class RegistrarHistoricoListener {
    private static final Logger LOG = LoggerFactory.getLogger(RegistrarHistoricoListener.class);

    @EventListener
    public void aoOcorrer(EventoDominio evento) {
        LOG.info("Auditoria: {}", evento);
    }
}
