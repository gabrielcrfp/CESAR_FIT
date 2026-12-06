package br.cesarfit.acesso;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.application.InstrutorComando;
import br.cesarfit.treino.application.SalvarInstrutor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Login único: o tipo de conta vem do que foi digitado — CPF (aluno), CREF (professor) ou usuário da gestão. */
@SpringBootTest
@Transactional
class EntrarNoSistemaTest {
    @Autowired EntrarNoSistema entrar;
    @Autowired Repositorio repositorio;
    @Autowired SalvarInstrutor salvarInstrutor;

    @Test
    void alunoEntraPeloCpfComOuSemMascara() {
        Registro aluno = new Registro("aluno", "Bia Souza", 0, null, "ATIVO", "");
        aluno.campos.put("cpf", "52998224725");
        Long id = repositorio.save(aluno).id;

        assertThat(entrar.executar("529.982.247-25", null)).isEqualTo(new Sessao(Perfil.ALUNO, id, "Bia Souza"));
        assertThatThrownBy(() -> entrar.executar("111.444.777-35", null)).hasMessageContaining("Nenhum aluno");
    }

    @Test
    void professorEntraPeloCrefSomenteSeAtivo() {
        var ativo = salvarInstrutor.executar(null, new InstrutorComando("Carla", "123456-G/PE", null, null, ""));
        assertThat(entrar.executar("123456-g/pe", null).id()).isEqualTo(ativo.id());

        salvarInstrutor.executar(ativo.id(), new InstrutorComando("Carla", "123456-G/PE", null, null, "INATIVO"));
        assertThatThrownBy(() -> entrar.executar("123456-G/PE", null)).hasMessageContaining("inativo");
        assertThatThrownBy(() -> entrar.executar("123", null)).hasMessageContaining("inválidos");
    }

    @Test
    void gestaoEntraComUsuarioESenha() {
        assertThat(entrar.executar("gestao", "gestao123").perfil()).isEqualTo(Perfil.GESTAO);
        assertThatThrownBy(() -> entrar.executar("gestao", "errada")).hasMessageContaining("inválidos");
        assertThatThrownBy(() -> entrar.executar("  ", null)).hasMessageContaining("Informe seu usuário");
    }
}
