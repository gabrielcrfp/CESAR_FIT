package br.cesarfit.treino.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.cesarfit.treino.application.*;
import br.cesarfit.treino.domain.*;
import br.cesarfit.treino.infrastructure.CatalogoInicialDeExercicios;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;

/** Demonstração dos exercícios: catálogo inicial (uma vez, sem duplicar nomes), upload e link. */
@SpringBootTest
class DemonstracaoTest {
    @Autowired CatalogoInicialDeExercicios catalogo;
    @Autowired ExercicioRepository exercicios;
    @Autowired JdbcTemplate jdbc;
    @Autowired EnviarDemonstracao enviar;
    @Autowired SalvarExercicio salvar;

    @BeforeEach
    @AfterEach
    void limpar() {
        jdbc.update("DELETE FROM carga_realizada");
        jdbc.update("DELETE FROM exercicio_solicitado");
        jdbc.update("DELETE FROM solicitacao_ficha");
        jdbc.update("DELETE FROM execucao_treino");
        jdbc.update("DELETE FROM item_prescrito");
        jdbc.update("DELETE FROM ficha");
        jdbc.update("DELETE FROM exercicio");
        jdbc.execute("CREATE TABLE IF NOT EXISTS cargas_iniciais (codigo VARCHAR(80) PRIMARY KEY)");
        jdbc.update("DELETE FROM cargas_iniciais WHERE codigo = 'treino-catalogo-inicial-v1'");
    }

    @Test
    void cadastraTodosOsGruposComAnimacaoExistente() {
        int cadastrados = catalogo.carregar();

        assertThat(cadastrados).isEqualTo(46);
        Set<GrupoMuscular> grupos = exercicios.todos().stream().map(Exercicio::grupo).collect(Collectors.toSet());
        assertThat(grupos).containsExactlyInAnyOrderElementsOf(Arrays.asList(GrupoMuscular.values()));
        for (Exercicio e : exercicios.todos()) {
            assertThat(e.demonstracao()).isNotNull();
            assertThat(new ClassPathResource("static" + e.demonstracao().caminho()).exists())
                    .as("animação de %s", e.nome()).isTrue();
        }
    }

    @Test
    void rodaUmaVezSoEMantemExercicioJaCadastrado() {
        Exercicio meu = Exercicio.cadastrar("supino reto com barra", "Peitoral", null, "Do professor");
        exercicios.salvar(meu);

        assertThat(catalogo.carregar()).isEqualTo(45);
        assertThat(catalogo.carregar()).isZero();
        Exercicio mantido = exercicios.porId(meu.id()).orElseThrow();
        assertThat(mantido.detalhes()).isEqualTo("Do professor");
        assertThat(mantido.demonstracao()).isNull();
    }

    @Test
    void demonstracaoAceitaCatalogoArquivoEnviadoOuLink() {
        assertThat(new Demonstracao("/exercicios/supino-reto.gif").doCatalogo()).isTrue();
        assertThat(new Demonstracao("https://site.com/rosca.gif").doCatalogo()).isFalse();
        assertThat(Demonstracao.de("  ")).isNull();
        assertThatThrownBy(() -> new Demonstracao("/exercicios/../senha.txt")).isInstanceOf(RegraDeTreinoViolada.class);
        assertThatThrownBy(() -> new Demonstracao("javascript:alert(1)")).isInstanceOf(RegraDeTreinoViolada.class);
    }

    @Test
    void enviaImagemESalvaNoExercicioComLinkOuArquivo() {
        byte[] gif = {'G', 'I', 'F', '8', '9', 'a', 1, 0, 1, 0};
        Demonstracao enviada = enviar.executar(gif);
        assertThat(enviada.caminho()).startsWith("/midias/exercicios/").endsWith(".gif");
        assertThatThrownBy(() -> enviar.executar("texto qualquer".getBytes())).isInstanceOf(RegraDeTreinoViolada.class);

        Exercicio rosca = salvar.executar(null,
                new ExercicioComando("Rosca Scott", "Bíceps", null, "", enviada.caminho()));
        assertThat(exercicios.porId(rosca.id()).orElseThrow().demonstracao()).isEqualTo(enviada);

        salvar.executar(rosca.id(), new ExercicioComando("Rosca Scott", "Bíceps", null, "", "https://site.com/scott.gif"));
        assertThat(exercicios.porId(rosca.id()).orElseThrow().demonstracao().caminho()).isEqualTo("https://site.com/scott.gif");

        salvar.executar(rosca.id(), new ExercicioComando("Rosca Scott", "Bíceps", null, "", ""));
        assertThat(exercicios.porId(rosca.id()).orElseThrow().demonstracao()).isNull();
    }
}
