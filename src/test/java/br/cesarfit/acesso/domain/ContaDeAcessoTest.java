package br.cesarfit.acesso.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.cesarfit.acesso.Perfil;
import br.cesarfit.acesso.infrastructure.Pbkdf2CifradorDeSenha;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Regras da senha e da conta, sem Spring. */
class ContaDeAcessoTest {
    final CifradorDeSenha cifrador = new Pbkdf2CifradorDeSenha();
    final LocalDateTime agora = LocalDateTime.of(2026, 12, 7, 10, 0);

    @Test
    void senhaPrecisaDeTamanhoLetraENumero() {
        assertThatThrownBy(() -> new NovaSenha("ab1")).hasMessageContaining("6 a 64");
        assertThatThrownBy(() -> new NovaSenha("abcdefg")).hasMessageContaining("letra e um número");
        assertThatThrownBy(() -> new NovaSenha("1234567")).hasMessageContaining("letra e um número");
        assertThat(new NovaSenha("treino1").valor()).isEqualTo("treino1");
        assertThat(new NovaSenha("treino1").toString()).doesNotContain("treino1");
    }

    @Test
    void guardaSoASenhaCifradaEConfere() {
        ContaDeAcesso conta = ContaDeAcesso.criar(Perfil.ALUNO, 7L, new NovaSenha("treino1"), cifrador, agora);
        assertThat(conta.senhaCifrada()).doesNotContain("treino1");
        assertThat(conta.aceita("treino1", cifrador)).isTrue();
        assertThat(conta.aceita("treino2", cifrador)).isFalse();
        assertThat(cifrador.cifrar("treino1")).isNotEqualTo(cifrador.cifrar("treino1"));
    }

    @Test
    void gestaoNaoTemContaDeAcesso() {
        assertThatThrownBy(() -> ContaDeAcesso.criar(Perfil.GESTAO, 1L, new NovaSenha("treino1"), cifrador, agora))
                .isInstanceOf(RegraDeAcessoViolada.class);
    }

    @Test
    void trocaRegistraADataDaAlteracao() {
        ContaDeAcesso conta = ContaDeAcesso.criar(Perfil.PROFESSOR, 3L, new NovaSenha("treino1"), cifrador, agora);
        conta.trocarSenha("treino1", new NovaSenha("novas2"), cifrador, agora.plusDays(2));
        assertThat(conta.senhaAlteradaEm()).isEqualTo(agora.plusDays(2));
        assertThat(conta.criadaEm()).isEqualTo(agora);
        assertThat(conta.aceita("novas2", cifrador)).isTrue();
    }
}
