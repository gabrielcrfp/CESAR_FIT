package br.cesarfit.manutencao.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OrdemDeManutencaoTest {
    private Defeito defeito(Gravidade g) {
        return new Defeito(10L, 1L, "Correia rasgada", g, null);
    }

    @Test
    void abrirDefinePrioridadePelaGravidadeEMarcaDefeito() {
        Defeito d = defeito(Gravidade.ALTA);
        OrdemDeManutencao o = OrdemDeManutencao.abrir(d, "João", new PrioridadePorGravidade());
        assertThat(o.prioridade()).isEqualTo(Prioridade.ALTA);
        assertThat(o.estado()).isEqualTo(EstadoOrdem.ABERTA);
        assertThat(d.situacao()).isEqualTo(Defeito.Situacao.EM_ORDEM);
        assertThat(o.historico()).hasSize(1);
    }

    @Test
    void naoAbreDuasOrdensParaOMesmoDefeito() {
        Defeito d = defeito(Gravidade.BAIXA);
        OrdemDeManutencao.abrir(d, "João", new PrioridadePorGravidade());
        assertThatThrownBy(() -> OrdemDeManutencao.abrir(d, "Ana", new PrioridadePorGravidade()))
                .isInstanceOf(RegraDeManutencaoViolada.class);
    }

    @Test
    void cicloDeEstados() {
        OrdemDeManutencao o = OrdemDeManutencao.abrir(defeito(Gravidade.MEDIA), "João", new PrioridadePorGravidade());
        assertThatThrownBy(o::concluir).hasMessageContaining("Inicie");
        o.iniciar();
        o.registrarIntervencao("Troca da correia");
        o.concluir();
        assertThat(o.estado()).isEqualTo(EstadoOrdem.CONCLUIDA);
        assertThat(o.historico()).hasSize(4);
        assertThatThrownBy(() -> o.registrarIntervencao("mais")).isInstanceOf(RegraDeManutencaoViolada.class);
    }

    @Test
    void responsavelObrigatorio() {
        assertThatThrownBy(() -> OrdemDeManutencao.abrir(defeito(Gravidade.ALTA), " ", new PrioridadePorGravidade()))
                .hasMessageContaining("responsável");
    }

    @Test
    void equipamentoNaoBloqueiaDuasVezes() {
        Equipamento e = new Equipamento(1L, "Esteira", "PAT-1", "", null);
        e.bloquear();
        assertThatThrownBy(e::bloquear).isInstanceOf(RegraDeManutencaoViolada.class);
        e.liberar();
        assertThat(e.situacao()).isEqualTo(Equipamento.Situacao.DISPONIVEL);
    }

    @Test
    void gravidadeAceitaTextoComAcento() {
        assertThat(Gravidade.de("Média")).isEqualTo(Gravidade.MEDIA);
    }
}
