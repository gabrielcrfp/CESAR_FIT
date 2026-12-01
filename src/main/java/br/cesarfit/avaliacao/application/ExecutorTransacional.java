package br.cesarfit.avaliacao.application;

import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Abre a transação de cada caso de uso. Fica em um bean separado porque o proxy do Spring
 * não intercepta métodos final, e ProcessoDeRegistro.executar precisa ser final.
 */
@Component
public class ExecutorTransacional {
    @Transactional
    public <T> T executar(Supplier<T> acao) {
        return acao.get();
    }
}
