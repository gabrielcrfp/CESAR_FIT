package br.cesarfit.avaliacao.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class MetaTest {
    private static final String INCOMPATIVEL = "Avaliação inicial incompatível ou igual ao alvo";
    private static final String POSTERIOR = "Selecione avaliação posterior da mesma medida e aluno";
    private final CalculoProgresso calculo = new ProgressoLinear();

    private static Avaliacao avaliacao(long id, long aluno, String medida, double valor) {
        return Avaliacao.reconstituir(id, aluno, new Medida(medida, "kg"), new Valor(valor), LocalDate.now(), List.of());
    }

    private static Meta meta() {
        return Meta.criar(1L, "Peso", 70, avaliacao(10, 1, "Peso", 80));
    }

    @Test
    void nasceAtivaComProgressoZeroEGuardaAAvaliacaoInicial() {
        Meta meta = Meta.criar(1L, "peso", 70, avaliacao(10, 1, "Peso", 80));
        assertThat(meta.estado()).isEqualTo(EstadoMeta.ATIVA);
        assertThat(meta.progresso().percentual()).isZero();
        assertThat(meta.valorInicial()).isEqualTo(80);
        assertThat(meta.avaliacaoInicialId()).isEqualTo(10);
    }

    @Test
    void rejeitaCriacaoInvalida() {
        assertThatThrownBy(() -> Meta.criar(1L, "Peso", 80, avaliacao(10, 1, "Peso", 80))).hasMessage(INCOMPATIVEL);
        assertThatThrownBy(() -> Meta.criar(1L, "Peso", 70, avaliacao(10, 2, "Peso", 80))).hasMessage(INCOMPATIVEL);
        assertThatThrownBy(() -> Meta.criar(1L, "Peso", 70, avaliacao(10, 1, "Gordura", 80))).hasMessage(INCOMPATIVEL);
        assertThatThrownBy(() -> Meta.criar(1L, "Peso", 0, avaliacao(10, 1, "Peso", 80)))
                .isInstanceOf(ErroDeNegocio.class);
        assertThatThrownBy(() -> Meta.criar(null, "Peso", 70, avaliacao(10, 1, "Peso", 80)))
                .isInstanceOf(ErroDeNegocio.class);
    }

    @Test
    void atingeEVoltaParaAtivaQuandoRegride() {
        Meta meta = meta();
        meta.registrarProgresso(avaliacao(11, 1, "Peso", 70), calculo);
        assertThat(meta.estado()).isEqualTo(EstadoMeta.ATINGIDA);
        meta.registrarProgresso(avaliacao(12, 1, "Peso", 75), calculo);
        assertThat(meta.estado()).isEqualTo(EstadoMeta.ATIVA);
        assertThat(meta.progresso().percentual()).isEqualTo(50);
        assertThat(meta.historico()).hasSize(2);
    }

    @Test
    void arredondaOPercentual() {
        Meta meta = meta();
        meta.registrarProgresso(avaliacao(11, 1, "Peso", 76.66), calculo);
        assertThat(meta.progresso().percentual()).isEqualTo(33);
    }

    @Test
    void rejeitaAvaliacaoQueNaoServeParaOProgresso() {
        Meta meta = meta();
        assertThatThrownBy(() -> meta.registrarProgresso(avaliacao(9, 1, "Peso", 75), calculo)).hasMessage(POSTERIOR);
        assertThatThrownBy(() -> meta.registrarProgresso(avaliacao(10, 1, "Peso", 75), calculo)).hasMessage(POSTERIOR);
        assertThatThrownBy(() -> meta.registrarProgresso(avaliacao(11, 2, "Peso", 75), calculo)).hasMessage(POSTERIOR);
        assertThatThrownBy(() -> meta.registrarProgresso(avaliacao(11, 1, "Gordura", 18), calculo)).hasMessage(POSTERIOR);
        assertThat(meta.historico()).isEmpty();
    }

    @Test
    void validaAvaliacaoEFeedback() {
        Medida peso = new Medida("Peso", "kg");
        assertThatThrownBy(() -> new Valor(-1)).hasMessage("Dados inválidos");
        assertThatThrownBy(() -> Avaliacao.registrar(1L, peso, new Valor(80), LocalDate.now().plusDays(1)))
                .hasMessage("A data da avaliação não pode estar no futuro");
        assertThatThrownBy(() -> Avaliacao.registrar(null, peso, new Valor(80), LocalDate.now()))
                .isInstanceOf(ErroDeNegocio.class);
        assertThatThrownBy(() -> new Feedback(" ")).hasMessage("Texto do feedback é obrigatório");
        assertThatThrownBy(() -> new Feedback("x".repeat(2001))).isInstanceOf(ErroDeNegocio.class);
        assertThat(new Feedback("x".repeat(2000)).texto()).hasSize(2000);
    }

    @Test
    void bloqueiaAlteracaoDeAvaliacaoVinculada() {
        Avaliacao avaliacao = avaliacao(10, 1, "Peso", 80);
        assertThatThrownBy(() -> avaliacao.alterarValor(new Valor(90), true))
                .hasMessage("Avaliação vinculada a meta não pode ser alterada");
        avaliacao.alterarValor(new Valor(90), false);
        assertThat(avaliacao.valor().quantia()).isEqualTo(90);
    }
}
