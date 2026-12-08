package br.cesarfit.acesso;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.application.InstrutorComando;
import br.cesarfit.treino.application.SalvarInstrutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Conta de acesso: primeiro acesso, login com senha, troca de senha, pedido de nova senha e redefinição pela gestão. */
@SpringBootTest
@Transactional
class EntrarNoSistemaTest {
    @Autowired EntrarNoSistema entrar;
    @Autowired CriarPrimeiroAcesso primeiroAcesso;
    @Autowired TrocarSenha trocarSenha;
    @Autowired RedefinirAcesso redefinir;
    @Autowired PedirRedefinicaoDeSenha esqueci;
    @Autowired ResponderPedidoDeRedefinicao responderPedido;
    @Autowired Repositorio repositorio;
    @Autowired SalvarInstrutor salvarInstrutor;
    @Autowired JdbcTemplate jdbc;

    Long alunoId;

    @BeforeEach
    void aluno() {
        jdbc.update("DELETE FROM pedido_redefinicao_senha");
        Registro aluno = new Registro("aluno", "Bia Souza", 0, null, "ATIVO", "");
        aluno.campos.put("cpf", "52998224725");
        aluno.campos.put("nascimento", "2001-03-15");
        alunoId = repositorio.save(aluno).id;
    }

    @Test
    void alunoSemContaFazPrimeiroAcessoConfirmandoONascimento() {
        var entrada = entrar.executar("529.982.247-25", "");
        assertThat(entrada.primeiroAcesso()).isTrue();
        assertThat(entrada.confirmacao()).isEqualTo("nascimento");

        assertThatThrownBy(() -> primeiroAcesso.executar("52998224725", "2001-03-16", "treino1", "treino1"))
                .hasMessageContaining("nascimento não confere");
        assertThatThrownBy(() -> primeiroAcesso.executar("52998224725", "2001-03-15", "treino1", "treino2"))
                .hasMessageContaining("confirmação");

        Sessao sessao = primeiroAcesso.executar("52998224725", "2001-03-15", "treino1", "treino1");
        assertThat(sessao).isEqualTo(new Sessao(Perfil.ALUNO, alunoId, "Bia Souza"));
        assertThat(jdbc.queryForObject("SELECT senha_cifrada FROM conta_acesso", String.class))
                .startsWith("pbkdf2$").doesNotContain("treino1");
        assertThatThrownBy(() -> primeiroAcesso.executar("52998224725", "2001-03-15", "outra1", "outra1"))
                .hasMessageContaining("já criou sua senha");
    }

    @Test
    void entraSomenteComASenhaCerta() {
        primeiroAcesso.executar("52998224725", "2001-03-15", "treino1", "treino1");

        assertThat(entrar.executar("529.982.247-25", "treino1").sessao().id()).isEqualTo(alunoId);
        assertThatThrownBy(() -> entrar.executar("52998224725", "errada1")).hasMessageContaining("CPF ou senha incorretos");
        assertThatThrownBy(() -> entrar.executar("52998224725", "")).hasMessageContaining("Informe sua senha");
        assertThatThrownBy(() -> entrar.executar("111.444.777-35", "x")).hasMessageContaining("Nenhum aluno");
    }

    @Test
    void trocaASenhaInformandoAAtual() {
        primeiroAcesso.executar("52998224725", "2001-03-15", "treino1", "treino1");

        assertThatThrownBy(() -> trocarSenha.executar(Perfil.ALUNO, alunoId, "errada1", "novas2", "novas2"))
                .hasMessageContaining("Senha atual incorreta");
        assertThatThrownBy(() -> trocarSenha.executar(Perfil.ALUNO, alunoId, "treino1", "treino1", "treino1"))
                .hasMessageContaining("diferente da atual");
        trocarSenha.executar(Perfil.ALUNO, alunoId, "treino1", "novas2", "novas2");

        assertThat(entrar.executar("52998224725", "novas2").sessao()).isNotNull();
        assertThatThrownBy(() -> entrar.executar("52998224725", "treino1")).hasMessageContaining("incorretos");
    }

    @Test
    void esqueciASenhaViraPedidoQueAGestaoLibera() {
        assertThatThrownBy(() -> esqueci.executar("52998224725")).hasMessageContaining("primeiro acesso");
        primeiroAcesso.executar("52998224725", "2001-03-15", "treino1", "treino1");

        assertThat(esqueci.executar("52998224725").novo()).isTrue();
        assertThat(esqueci.executar("52998224725").novo()).isFalse();
        assertThat(responderPedido.pendentes()).singleElement()
                .satisfies(p -> assertThat(p.pessoaId()).isEqualTo(alunoId));
        // Enquanto a gestão não libera, a senha atual continua valendo.
        assertThat(entrar.executar("52998224725", "treino1").sessao()).isNotNull();

        responderPedido.liberar(responderPedido.pendentes().get(0).id());
        assertThat(responderPedido.pendentes()).isEmpty();
        assertThat(entrar.executar("52998224725", "").primeiroAcesso()).isTrue();
    }

    @Test
    void gestaoRedefineOAcessoEAPessoaCriaNovaSenha() {
        assertThat(redefinir.situacao(Perfil.ALUNO, alunoId).temSenha()).isFalse();
        assertThatThrownBy(() -> redefinir.executar(Perfil.ALUNO, alunoId)).hasMessageContaining("ainda não criou senha");
        primeiroAcesso.executar("52998224725", "2001-03-15", "treino1", "treino1");
        assertThat(redefinir.situacao(Perfil.ALUNO, alunoId).temSenha()).isTrue();

        redefinir.executar(Perfil.ALUNO, alunoId);

        assertThat(entrar.executar("52998224725", "treino1").primeiroAcesso()).isTrue();
    }

    @Test
    void professorConfirmaOTelefoneEPrecisaEstarAtivo() {
        var carla = salvarInstrutor.executar(null, new InstrutorComando("Carla", "123456-G/PE", null, "(81) 98888-1234", ""));
        assertThat(entrar.executar("123456-g/pe", null).confirmacao()).isEqualTo("telefone");
        assertThatThrownBy(() -> primeiroAcesso.executar("123456-G/PE", "81 90000-0000", "aulas12", "aulas12"))
                .hasMessageContaining("telefone não confere");
        assertThat(primeiroAcesso.executar("123456-G/PE", "81988881234", "aulas12", "aulas12").id()).isEqualTo(carla.id());

        salvarInstrutor.executar(carla.id(), new InstrutorComando("Carla", "123456-G/PE", null, "(81) 98888-1234", "INATIVO"));
        assertThatThrownBy(() -> entrar.executar("123456-G/PE", "aulas12")).hasMessageContaining("inativo");
    }

    @Test
    void gestaoEntraComUsuarioESenha() {
        assertThat(entrar.executar("gestao", "gestao123").sessao().perfil()).isEqualTo(Perfil.GESTAO);
        assertThatThrownBy(() -> entrar.executar("gestao", "errada")).hasMessageContaining("inválidos");
        assertThatThrownBy(() -> entrar.executar("  ", null)).hasMessageContaining("Informe seu usuário");
    }
}
