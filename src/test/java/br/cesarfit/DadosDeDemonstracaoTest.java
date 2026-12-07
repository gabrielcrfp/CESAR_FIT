package br.cesarfit;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.acesso.EntrarNoSistema;
import br.cesarfit.acesso.Perfil;
import br.cesarfit.treino.domain.InstrutorRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Os dados de demonstração permitem entrar como professor e como aluno logo na primeira execução. */
@SpringBootTest
class DadosDeDemonstracaoTest {
    @Autowired DadosDeDemonstracao dados;
    @Autowired EntrarNoSistema entrar;
    @Autowired Repositorio repositorio;
    @Autowired InstrutorRepository instrutores;
    @Autowired JdbcTemplate jdbc;

    @AfterEach
    void limpar() {
        jdbc.update("DELETE FROM cargas_iniciais WHERE codigo = 'dados-demonstracao-v1'");
        repositorio.findByTipoOrderByIdAsc("matricula").forEach(repositorio::delete);
        repositorio.findByTipoOrderByIdAsc("aluno").forEach(repositorio::delete);
        jdbc.update("DELETE FROM instrutor");
    }

    @Test
    void criaProfessorEAlunoMatriculadoUmaVezSo() {
        dados.carregar();
        dados.carregar();

        assertThat(entrar.executar("123456-G/PE", "").perfil()).isEqualTo(Perfil.PROFESSOR);
        assertThat(entrar.executar("529.982.247-25", "").perfil()).isEqualTo(Perfil.ALUNO);
        assertThat(instrutores.todos()).hasSize(1);
        assertThat(repositorio.findByTipoOrderByIdAsc("aluno")).hasSize(1);
        assertThat(repositorio.findByTipoOrderByIdAsc("matricula")).hasSize(1);
    }
}
