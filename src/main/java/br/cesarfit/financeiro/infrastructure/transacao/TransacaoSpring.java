package br.cesarfit.financeiro.infrastructure.transacao;

import br.cesarfit.financeiro.application.TransacaoFinanceira;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransacaoSpring implements TransacaoFinanceira {
    @Override
    @Transactional
    public <T> T executar(Supplier<T> acao) {
        return acao.get();
    }
}
