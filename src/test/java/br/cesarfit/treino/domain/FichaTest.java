package br.cesarfit.treino.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Regras do agregado Ficha, sem Spring nem banco. */
class FichaTest {
    final LocalDate hoje = LocalDate.now();
    final Instrutor carla = Instrutor.reconstituir(1L, "Carla", new Cref("123456-g/pe"), null, null, true);
    final Exercicio supino = Exercicio.reconstituir(10L, "Supino reto", GrupoMuscular.PEITORAL, Nivel.INICIANTE, null, null);
    final Exercicio terra = Exercicio.reconstituir(11L, "Levantamento terra", GrupoMuscular.COSTAS, Nivel.AVANCADO, null, null);
    final Map<Long, Exercicio> catalogo = Map.of(10L, supino, 11L, terra);

    DadosDaFicha dados(List<ItemPrescrito> itens, String justificativa) {
        return new DadosDaFicha("Treino A", carla, "Hipertrofia", null,
                Vigencia.definir(hoje, "8", null, hoje), itens, catalogo, justificativa);
    }

    ItemPrescrito item(Exercicio e, String divisao, String repeticoes, String carga) {
        return ItemPrescrito.criar(e, divisao, "3", repeticoes, "60", carga, "");
    }

    @Test
    void prescreveFichaVigenteComFaixaECarga() {
        Ficha ficha = Ficha.prescrever(1L, Nivel.INICIANTE, true, dados(List.of(item(supino, "A", "8 a 12", "20,5")), null));
        assertThat(ficha.vigente()).isTrue();
        assertThat(ficha.itens().get(0).repeticoes()).hasToString("8-12");
        assertThat(ficha.itens().get(0).carga()).isEqualTo(20.5);
        assertThat(ficha.vigencia().validade()).isEqualTo(hoje.plusWeeks(8));
        assertThat(ficha.resumo()).isEqualTo("Hipertrofia · 1 exercício(s) · Treino A");
    }

    @Test
    void exercicioAcimaDoNivelExigeJustificativa() {
        List<ItemPrescrito> itens = List.of(item(terra, "B", "5", ""));
        assertThatThrownBy(() -> Ficha.prescrever(1L, Nivel.INICIANTE, true, dados(itens, "")))
                .hasMessageContaining("não é compatível com o aluno");
        Ficha ficha = Ficha.prescrever(1L, Nivel.INICIANTE, true, dados(itens, "Acompanhado pelo instrutor"));
        assertThat(ficha.justificativaNivel()).isEqualTo("Acompanhado pelo instrutor");
        assertThat(Ficha.prescrever(1L, Nivel.AVANCADO, true, dados(itens, "ignorada")).justificativaNivel()).isNull();
    }

    @Test
    void substituidaNaoPodeSerAlteradaEVigenteNaoPodeSerExcluida() {
        Ficha ficha = Ficha.prescrever(1L, Nivel.INICIANTE, true, dados(List.of(item(supino, "A", "10", "")), null));
        assertThatThrownBy(ficha::garantirQuePodeSerExcluida).hasMessageContaining("não pode ser excluída");
        ficha.substituir();
        ficha.garantirQuePodeSerExcluida();
        assertThatThrownBy(() -> ficha.alterar(Nivel.INICIANTE, dados(List.of(item(supino, "A", "10", "")), null)))
                .hasMessageContaining("substituída");
    }

    @Test
    void validaRegrasDaPrescricao() {
        assertThatThrownBy(() -> Ficha.prescrever(1L, Nivel.INICIANTE, false, dados(List.of(item(supino, "A", "10", "")), null)))
                .hasMessageContaining("inativo");
        assertThatThrownBy(() -> Ficha.prescrever(1L, Nivel.INICIANTE, true, dados(List.of(), null)))
                .hasMessageContaining("ao menos um exercício");
        assertThatThrownBy(() -> Ficha.prescrever(1L, Nivel.INICIANTE, true,
                dados(List.of(item(supino, "A", "10", ""), item(supino, "B", "10", "")), null)))
                .hasMessageContaining("mais de uma vez");
        Instrutor inativo = Instrutor.reconstituir(2L, "Diego", new Cref("654321-P/SP"), null, null, false);
        DadosDaFicha comInativo = new DadosDaFicha("T", inativo, "Força", null, Vigencia.definir(hoje, "4", null, hoje),
                List.of(item(supino, "A", "10", "")), catalogo, null);
        assertThatThrownBy(() -> Ficha.prescrever(1L, Nivel.INICIANTE, true, comInativo)).hasMessageContaining("está inativo");
    }

    @Test
    void validaObjetosDeValor() {
        assertThatThrownBy(() -> Repeticoes.de("12-8")).hasMessageContaining("segundo número");
        assertThatThrownBy(() -> Divisao.de("Z")).hasMessageContaining("Divisão inválida");
        assertThatThrownBy(() -> new Cref("12345")).hasMessageContaining("000000-G/UF");
        assertThat(Vigencia.definir(hoje, "INDETERMINADA", null, hoje).validade()).isNull();
        assertThatThrownBy(() -> Vigencia.definir(hoje, "PERSONALIZADA", hoje.plusDays(181), hoje))
                .hasMessageContaining("180 dias");
        assertThatThrownBy(() -> Vigencia.definir(hoje, "3", null, hoje)).hasMessageContaining("duração");
        assertThatThrownBy(() -> ItemPrescrito.criar(supino, "A", "0", "10", "60", "", ""))
                .hasMessageContaining("séries de Supino reto");
    }
}
