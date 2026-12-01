package br.cesarfit.avaliacao.application.ouvintes;

import br.cesarfit.avaliacao.domain.eventos.MetaAtingida;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Observer: sugere feedback de conclusão; não altera o estado da meta. */
@Component
public class MetaAtingidaListener {
    private final Map<Long, String> sugestoes = new ConcurrentHashMap<>();

    @EventListener
    public void aoAtingir(MetaAtingida evento) {
        sugestoes.put(evento.metaId(), "Meta atingida! Registre um feedback de conclusão para o aluno.");
    }

    public Optional<String> retirarSugestao(Long metaId) {
        return Optional.ofNullable(sugestoes.remove(metaId));
    }
}
