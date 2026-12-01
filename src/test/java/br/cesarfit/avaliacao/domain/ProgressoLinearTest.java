package br.cesarfit.avaliacao.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ProgressoLinearTest {
    private final CalculoProgresso calculo = new ProgressoLinear();

    @Test
    void calculaMetaDeReducao() {
        assertThat(calculo.calcular(80, 70, 75)).isEqualTo(50);
    }

    @Test
    void calculaMetaDeAumento() {
        assertThat(calculo.calcular(40, 60, 60)).isEqualTo(100);
    }

    @Test
    void ficaNegativoQuandoSeAfastaDoAlvo() {
        assertThat(calculo.calcular(80, 70, 85)).isEqualTo(-50);
    }

    @Test
    void rejeitaAlvoIgualAoInicial() {
        assertThatThrownBy(() -> calculo.calcular(80, 80, 75))
                .isInstanceOf(ErroDeNegocio.class).hasMessage("Alvo igual ao inicial");
    }

    @Test
    void decoratorMantemOCalculoEAlertaSomenteNaRegressao() {
        AlertaRegressaoDecorator decorado = new AlertaRegressaoDecorator(calculo);
        assertThat(decorado.calcular(80, 70, 75)).isEqualTo(50);
        assertThat(decorado.alerta(new Progresso(50), new Progresso(20)))
                .contains("Alerta: o progresso caiu de 50% para 20%");
        assertThat(decorado.alerta(new Progresso(50), new Progresso(50))).isEmpty();
        assertThat(decorado.alerta(new Progresso(50), new Progresso(80))).isEmpty();
    }
}
