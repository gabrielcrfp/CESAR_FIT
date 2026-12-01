package br.cesarfit.avaliacao.infrastructure.decorator;

import br.cesarfit.avaliacao.domain.AlertaRegressaoDecorator;
import br.cesarfit.avaliacao.domain.CalculoProgresso;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Envolve a estratégia escolhida em AvaliacaoConfig com o alerta de regressão. */
@Configuration
public class DecoratorConfig {
    @Bean
    public AlertaRegressaoDecorator alertaRegressao(@Qualifier("estrategiaProgresso") CalculoProgresso estrategia) {
        return new AlertaRegressaoDecorator(estrategia);
    }
}
