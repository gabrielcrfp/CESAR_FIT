package br.cesarfit.aulas.infrastructure;

import br.cesarfit.aulas.application.Transacao;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Executa cada caso de uso de Aulas numa transação. É sincronizado para que duas reservas
 * simultâneas não ocupem a mesma última vaga.
 */
@Component
public class AulasTransacao implements Transacao {
    @Override
    @Transactional
    public synchronized <T> T executar(Supplier<T> acao) {
        return acao.get();
    }
}
