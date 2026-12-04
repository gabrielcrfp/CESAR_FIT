package br.cesarfit.manutencao.infrastructure;

import br.cesarfit.manutencao.application.Transacao;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SpringTransacaoManutencao implements Transacao {
    @Override
    @Transactional
    public synchronized <T> T executar(Supplier<T> acao) {
        return acao.get();
    }
}
