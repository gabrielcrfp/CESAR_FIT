package br.cesarfit.treino.infrastructure;

import br.cesarfit.treino.application.Transacao;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SpringTransacao implements Transacao {
    @Override
    @Transactional
    public synchronized <T> T executar(Supplier<T> acao) {
        return acao.get();
    }
}
