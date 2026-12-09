package br.cesarfit.acesso.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.cesarfit.acesso.Perfil;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Ciclo do pedido de "esqueci minha senha", sem Spring. */
class PedidoDeRedefinicaoTest {
    final LocalDateTime agora = LocalDateTime.of(2026, 12, 8, 9, 0);

    @Test
    void nascePendenteParaAlunoOuProfessor() {
        PedidoDeRedefinicao pedido = PedidoDeRedefinicao.abrir(Perfil.ALUNO, 7L, agora);
        assertThat(pedido.estado()).isEqualTo(PedidoDeRedefinicao.Estado.PENDENTE);
        assertThat(pedido.pendente()).isTrue();
        assertThat(pedido.pedidoEm()).isEqualTo(agora);
        assertThatThrownBy(() -> PedidoDeRedefinicao.abrir(Perfil.GESTAO, 1L, agora)).hasMessageContaining("alunos e professores");
        assertThatThrownBy(() -> PedidoDeRedefinicao.abrir(Perfil.PROFESSOR, null, agora)).hasMessageContaining("Pessoa");
    }

    @Test
    void gestaoLiberaOuRecusaUmaVezSo() {
        PedidoDeRedefinicao liberado = PedidoDeRedefinicao.abrir(Perfil.ALUNO, 7L, agora);
        liberado.liberar(agora.plusHours(1));
        assertThat(liberado.estado()).isEqualTo(PedidoDeRedefinicao.Estado.LIBERADO);
        assertThat(liberado.respondidoEm()).isEqualTo(agora.plusHours(1));
        assertThatThrownBy(() -> liberado.recusar(agora)).hasMessageContaining("já foi respondido");

        PedidoDeRedefinicao recusado = PedidoDeRedefinicao.abrir(Perfil.PROFESSOR, 3L, agora);
        recusado.recusar(agora);
        assertThat(recusado.estado()).isEqualTo(PedidoDeRedefinicao.Estado.RECUSADO);
        assertThatThrownBy(() -> recusado.liberar(agora)).hasMessageContaining("já foi respondido");
    }
}
