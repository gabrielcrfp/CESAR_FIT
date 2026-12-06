package br.cesarfit.treino.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.application.*;
import br.cesarfit.treino.domain.*;
import io.cucumber.java.Before;
import io.cucumber.java.pt.*;
import io.cucumber.spring.CucumberContextConfiguration;
import java.time.LocalDate;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

/** Passos dos cenários do Treino: chamam os casos de uso com os adaptadores reais sobre o banco. */
@CucumberContextConfiguration
@SpringBootTest
public class TreinoSteps {
    @Autowired JdbcTemplate jdbc;
    @Autowired Repositorio repositorio;
    @Autowired SalvarExercicio salvarExercicio;
    @Autowired ExcluirExercicio excluirExercicio;
    @Autowired SalvarInstrutor salvarInstrutor;
    @Autowired ExcluirInstrutor excluirInstrutor;
    @Autowired CriarFicha criarFicha;
    @Autowired AlterarFicha alterarFicha;
    @Autowired ExcluirFicha excluirFicha;
    @Autowired FichaRepository fichas;
    @Autowired ExercicioRepository exercicios;
    @Autowired ConsultarTreino consultar;
    @Autowired EnviarDemonstracao enviarDemonstracao;

    private final Map<String, Long> alunos = new HashMap<>();
    private final Map<String, Instrutor> instrutores = new HashMap<>();
    private final Map<String, Long> equipamentos = new HashMap<>();
    private String erro;
    private String demonstracaoEnviada;

    @Before
    public void limpar() {
        JdbcTestUtils.deleteFromTables(jdbc, "item_prescrito", "ficha", "exercicio", "instrutor", "registro_campos", "registro");
        alunos.clear();
        instrutores.clear();
        equipamentos.clear();
        erro = null;
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (RegraDeTreinoViolada e) {
            erro = e.getMessage();
        }
    }

    // ---------- Contexto

    @Dado("o aluno ativo {string}")
    public void alunoAtivo(String nome) {
        alunos.put(nome, repositorio.save(new Registro("aluno", nome, 0, null, "ATIVO", "")).id);
    }

    @Dado("o aluno inativo {string}")
    public void alunoInativo(String nome) {
        alunos.put(nome, repositorio.save(new Registro("aluno", nome, 0, null, "INATIVO", "")).id);
    }

    @Dado("o instrutor {string} com CREF {string}")
    public void instrutor(String nome, String cref) {
        instrutores.put(nome, salvarInstrutor.executar(null, new InstrutorComando(nome, cref, "Musculação", null, "")));
    }

    @Dado("a instrutora {string} fica inativa")
    public void instrutoraInativa(String nome) {
        Instrutor i = instrutores.get(nome);
        salvarInstrutor.executar(i.id(), new InstrutorComando(nome, i.cref().valor(), null, null, "INATIVO"));
    }

    @Dado("o exercício {string} do grupo {string}")
    public void exercicio(String nome, String grupo) {
        salvarExercicio.executar(null, new ExercicioComando(nome, grupo, null, null));
    }

    @Dado("o equipamento {string} em manutenção")
    public void equipamentoEmManutencao(String nome) {
        equipamentos.put(nome, repositorio.save(new Registro("equipamento", nome, 0, null, "BLOQUEADO", "")).id);
    }

    @Dado("o exercício {string} do grupo {string} no equipamento {string}")
    public void exercicioComEquipamento(String nome, String grupo, String equipamento) {
        salvarExercicio.executar(null, new ExercicioComando(nome, grupo, equipamentos.get(equipamento), null));
    }

    @Dado("que {string} já tem a ficha {string} com {string} no treino {string}")
    public void jaTemFicha(String aluno, String titulo, String exercicio, String divisao) {
        criarFicha.executar(comando(aluno, titulo, "Carla", "8", List.of(item(exercicio, divisao))));
    }

    // ---------- Ações

    @Quando("a instrutora {string} prescreve a ficha {string} para {string} com {string} no treino {string} por {string} semanas")
    public void prescreve(String instrutor, String titulo, String aluno, String exercicio, String divisao, String semanas) {
        tentar(() -> criarFicha.executar(comando(aluno, titulo, instrutor, semanas, List.of(item(exercicio, divisao)))));
    }

    @Quando("a instrutora {string} prescreve para {string} uma ficha com {int} exercícios no treino {string}")
    public void prescreveMuitos(String instrutor, String aluno, int quantidade, String divisao) {
        List<FichaComando.Item> itens = new ArrayList<>();
        for (int n = 1; n <= quantidade; n++) {
            Exercicio e = salvarExercicio.executar(null, new ExercicioComando("Exercício " + n, "Corpo inteiro", null, null));
            itens.add(new FichaComando.Item(e.id(), divisao, "3", "10", "60", "", ""));
        }
        tentar(() -> criarFicha.executar(comando(aluno, "Treino longo", instrutor, "8", itens)));
    }

    @Quando("a instrutora {string} prescreve para {string} uma ficha com {string} nos treinos {string} e {string}")
    public void prescreveRepetido(String instrutor, String aluno, String exercicio, String divisao1, String divisao2) {
        tentar(() -> criarFicha.executar(comando(aluno, "Treino", instrutor, "8",
                List.of(item(exercicio, divisao1), item(exercicio, divisao2)))));
    }

    @Quando("renovo a ficha {string} com o título {string}")
    public void renovo(String titulo, String novoTitulo) {
        Ficha modelo = ficha(titulo);
        tentar(() -> criarFicha.executar(copia(modelo, novoTitulo, LocalDate.now())));
    }

    @Quando("altero o título da ficha {string} para {string}")
    public void alteroTitulo(String titulo, String novoTitulo) {
        Ficha atual = ficha(titulo);
        tentar(() -> alterarFicha.executar(atual.id(), copia(atual, novoTitulo, atual.vigencia().inicio())));
    }

    @Quando("excluo a ficha {string}")
    public void excluoFicha(String titulo) {
        erro = null;
        Long id = ficha(titulo).id();
        tentar(() -> excluirFicha.executar(id));
    }

    @Quando("cadastro o exercício {string} do grupo {string}")
    public void cadastroExercicio(String nome, String grupo) {
        tentar(() -> salvarExercicio.executar(null, new ExercicioComando(nome, grupo, null, null)));
    }

    @Quando("cadastro o exercício {string} do grupo {string} com a demonstração {string}")
    public void cadastroComDemonstracao(String nome, String grupo, String demonstracao) {
        tentar(() -> salvarExercicio.executar(null, new ExercicioComando(nome, grupo, null, null, demonstracao)));
    }

    @Quando("envio uma imagem GIF como demonstração do exercício {string}")
    public void envioGif(String nome) {
        tentar(() -> {
            demonstracaoEnviada = enviarDemonstracao.executar(new byte[] {'G', 'I', 'F', '8', '9', 'a', 1, 0, 1, 0}).caminho();
            Exercicio e = exercicioPorNome(nome);
            salvarExercicio.executar(e.id(), new ExercicioComando(e.nome(), e.grupo().rotulo(), null, null, demonstracaoEnviada));
        });
    }

    @Quando("envio um arquivo de texto como demonstração")
    public void envioTexto() {
        tentar(() -> enviarDemonstracao.executar("anotações do treino".getBytes()));
    }

    @Quando("removo a demonstração do exercício {string}")
    public void removoDemonstracao(String nome) {
        Exercicio e = exercicioPorNome(nome);
        tentar(() -> salvarExercicio.executar(e.id(), new ExercicioComando(e.nome(), e.grupo().rotulo(), null, null, "")));
    }

    @Quando("excluo o exercício {string}")
    public void excluoExercicio(String nome) {
        tentar(() -> excluirExercicio.executar(exercicioPorNome(nome).id()));
    }

    @Quando("cadastro o instrutor {string} com CREF {string}")
    public void cadastroInstrutor(String nome, String cref) {
        tentar(() -> salvarInstrutor.executar(null, new InstrutorComando(nome, cref, null, null, "")));
    }

    @Quando("excluo o instrutor {string}")
    public void excluoInstrutor(String nome) {
        tentar(() -> excluirInstrutor.executar(instrutores.get(nome).id()));
    }

    // ---------- Verificações

    @Então("{string} tem a ficha {string} vigente")
    public void temFichaVigente(String aluno, String titulo) {
        assertThat(erro).isNull();
        List<Ficha> vigentes = fichas.doAluno(alunos.get(aluno)).stream().filter(Ficha::vigente).toList();
        assertThat(vigentes).extracting(Ficha::titulo).containsExactly(titulo);
    }

    @Então("a ficha {string} vale até {int} semanas depois de hoje")
    public void validade(String titulo, int semanas) {
        assertThat(ficha(titulo).vigencia().validade()).isEqualTo(LocalDate.now().plusWeeks(semanas));
    }

    @Então("a ficha {string} fica {string}")
    public void estado(String titulo, String estado) {
        assertThat(ficha(titulo).estado()).hasToString(estado);
    }

    @Então("a ficha {string} tem os mesmos exercícios da ficha {string}")
    public void mesmosExercicios(String titulo, String original) {
        assertThat(ficha(titulo).itens()).isEqualTo(ficha(original).itens());
    }

    @Então("a ficha {string} existe")
    public void fichaExiste(String titulo) {
        assertThat(erro).isNull();
        assertThat(fichas.todas()).extracting(Ficha::titulo).contains(titulo);
    }

    @Então("a ficha {string} não existe mais")
    public void fichaNaoExiste(String titulo) {
        assertThat(erro).isNull();
        assertThat(fichas.todas()).extracting(Ficha::titulo).doesNotContain(titulo);
    }

    @Então("o exercício {string} não existe mais")
    public void exercicioNaoExiste(String nome) {
        assertThat(erro).isNull();
        assertThat(exercicios.todos()).extracting(Exercicio::nome).doesNotContain(nome);
    }

    @Então("o exercício {string} aparece com o equipamento em manutenção")
    public void exercicioEmManutencao(String nome) {
        assertThat(consultar.exercicios()).filteredOn(c -> c.exercicio().nome().equals(nome)).singleElement()
                .extracting(ConsultarTreino.ExercicioConsultado::equipamentoEmManutencao).isEqualTo(true);
    }

    @Então("o exercício {string} tem a demonstração {string}")
    public void temDemonstracao(String nome, String caminho) {
        assertThat(erro).isNull();
        assertThat(exercicioPorNome(nome).demonstracao()).isEqualTo(new Demonstracao(caminho));
    }

    @Então("o exercício {string} mostra a imagem enviada")
    public void mostraImagemEnviada(String nome) {
        assertThat(erro).isNull();
        assertThat(demonstracaoEnviada).startsWith("/midias/exercicios/").endsWith(".gif");
        assertThat(exercicioPorNome(nome).demonstracao().caminho()).isEqualTo(demonstracaoEnviada);
    }

    @Então("o exercício {string} fica sem demonstração")
    public void semDemonstracao(String nome) {
        assertThat(erro).isNull();
        assertThat(exercicioPorNome(nome).demonstracao()).isNull();
    }

    @Então("vejo o erro contendo {string}")
    public void vejoErro(String trecho) {
        assertThat(erro).contains(trecho);
    }

    // ---------- Apoio

    private Ficha ficha(String titulo) {
        return fichas.todas().stream().filter(f -> f.titulo().equals(titulo)).findFirst().orElseThrow();
    }

    private Exercicio exercicioPorNome(String nome) {
        return exercicios.todos().stream().filter(e -> e.nome().equals(nome)).findFirst().orElseThrow();
    }

    private FichaComando.Item item(String exercicio, String divisao) {
        return new FichaComando.Item(exercicioPorNome(exercicio).id(), divisao, "3", "8-12", "60", "", "");
    }

    private FichaComando comando(String aluno, String titulo, String instrutor, String semanas, List<FichaComando.Item> itens) {
        return new FichaComando(alunos.get(aluno), titulo, instrutores.get(instrutor).id(), "Hipertrofia", null,
                LocalDate.now(), semanas, null, itens);
    }

    /** Reaproveita exercícios, parâmetros, objetivo e duração de uma ficha (usado em Renovar e Alterar). */
    private FichaComando copia(Ficha f, String titulo, LocalDate inicio) {
        List<FichaComando.Item> itens = f.itens().stream().map(i -> new FichaComando.Item(i.exercicioId(),
                i.divisao().name(), String.valueOf(i.series()), String.valueOf(i.repeticoes()),
                String.valueOf(i.descansoSegundos()), i.carga() == null ? "" : String.valueOf(i.carga()),
                i.observacao())).toList();
        Vigencia v = f.vigencia();
        return new FichaComando(f.alunoId(), titulo, f.instrutorId(), f.objetivo().rotulo(), f.observacoes(), inicio,
                v.duracao().codigo(), v.duracao() == Duracao.PERSONALIZADA ? v.validade() : null, itens);
    }
}
