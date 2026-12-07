package br.cesarfit.matriculas.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.Operacoes;
import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import io.cucumber.java.Before;
import io.cucumber.java.pt.*;
import io.cucumber.spring.CucumberContextConfiguration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.function.Supplier;

/** Cenários de Matrículas: planos, alunos, matrícula (contratar, renovar, cancelar) e convidados do Premium. */
@CucumberContextConfiguration
@SpringBootTest
public class MatriculasSteps {
    @Autowired JdbcTemplate jdbc;
    @Autowired Repositorio repositorio;
    @Autowired Operacoes operacoes;
    @Autowired TransactionTemplate transacao;

    private final Map<String, Long> planos = new HashMap<>();
    private final Map<String, Long> alunos = new HashMap<>();
    private int cpfs;
    private String erro;

    @Before
    public void limpar() {
        jdbc.update("DELETE FROM conta_acesso");
        jdbc.update("DELETE FROM carga_realizada");
        jdbc.update("DELETE FROM exercicio_solicitado");
        jdbc.update("DELETE FROM solicitacao_ficha");
        jdbc.update("DELETE FROM execucao_treino");
        jdbc.update("DELETE FROM item_prescrito");
        jdbc.update("DELETE FROM ficha");
        jdbc.update("DELETE FROM instrutor");
        jdbc.update("DELETE FROM registro_campos");
        jdbc.update("DELETE FROM registro");
        erro = null;
    }

    /** Os campos do registro são carregados sob demanda: as leituras dos passos rodam numa transação. */
    private <T> T lendo(Supplier<T> leitura) {
        return transacao.execute(status -> leitura.get());
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
            erro = null;
        } catch (IllegalArgumentException e) {
            erro = e.getMessage();
        }
    }

    /** CPF válido diferente a cada chamada, para os alunos que não precisam de um CPF específico. */
    private String novoCpf() {
        String base = String.format("%09d", 100000000 + (++cpfs) * 7919);
        StringBuilder cpf = new StringBuilder(base);
        for (int n = 9; n <= 10; n++) {
            int soma = 0;
            for (int j = 0; j < n; j++) soma += (cpf.charAt(j) - '0') * (n + 1 - j);
            int d = 11 - soma % 11;
            cpf.append(d >= 10 ? 0 : d);
        }
        return cpf.toString();
    }

    private Registro cadastrarAluno(String nome, String cpf, String situacao) {
        Map<String, String> campos = new HashMap<>();
        campos.put("cpf", cpf);
        campos.put("email", nome.toLowerCase() + "@exemplo.com");
        campos.put("telefone", "81999990000");
        campos.put("nascimento", "2000-01-01");
        campos.put("situacao", situacao);
        Registro aluno = operacoes.cadastrarAluno(null, nome, campos, null).aluno();
        alunos.put(nome, aluno.id);
        return aluno;
    }

    private List<Registro> matriculas(String aluno) {
        return repositorio.findByTipoAndReferenciaOrderByIdAsc("matricula", alunos.get(aluno));
    }

    private Registro ultimaMatricula(String aluno) {
        List<Registro> lista = matriculas(aluno);
        return lista.get(lista.size() - 1);
    }

    private void matricular(String aluno, String plano) {
        operacoes.salvar("matricula", aluno, 0, alunos.get(aluno), String.valueOf(planos.get(plano)), Map.of());
    }

    private void cancelar(String aluno) {
        operacoes.salvar("cancelarMatricula", "Cancelamento", 0, ultimaMatricula(aluno).id, "", Map.of());
    }

    private Long convidado(String aluno, String nome) {
        return operacoes.consultarConvidados(alunos.get(aluno)).convidados().stream()
            .filter(c -> c.nome().equals(nome)).findFirst().orElseThrow().id();
    }

    @Dado("um plano {string} de R$ {int} com duração de {int} dias")
    public void umPlano(String nome, int valor, int dias) {
        planos.put(nome, operacoes.salvar("plano", nome, valor, null, "", Map.of("duracao", String.valueOf(dias))).id);
    }

    @Dado("um plano {string} de R$ {int} com duração de {int} dias que permite convidados")
    public void umPlanoComConvidados(String nome, int valor, int dias) {
        umPlano(nome, valor, dias);
        // O benefício de convidados não vem da tela: é definido na carga inicial dos planos.
        transacao.executeWithoutResult(status -> {
            Registro plano = repositorio.findById(planos.get(nome)).orElseThrow();
            plano.campos.put("permiteConvidados", "true");
            repositorio.save(plano);
        });
    }

    @Quando("cadastro um plano {string} de R$ {int} com duração de {int} dias")
    public void cadastroUmPlano(String nome, int valor, int dias) {
        tentar(() -> umPlano(nome, valor, dias));
    }

    @Dado("o aluno {string} cadastrado com o CPF {string}")
    public void alunoComCpf(String nome, String cpf) {
        cadastrarAluno(nome, cpf, "ATIVO");
    }

    @Dado("o aluno {string} cadastrado")
    public void alunoCadastrado(String nome) {
        cadastrarAluno(nome, novoCpf(), "ATIVO");
    }

    @Dado("o aluno inativo {string} cadastrado")
    public void alunoInativo(String nome) {
        cadastrarAluno(nome, novoCpf(), "INATIVO");
    }

    @Quando("cadastro o aluno {string} com o CPF {string}")
    public void cadastroAluno(String nome, String cpf) {
        tentar(() -> cadastrarAluno(nome, cpf, "ATIVO"));
    }

    @Dado("{string} matriculada no plano {string}")
    public void matriculada(String aluno, String plano) {
        matricular(aluno, plano);
    }

    @Quando("matriculo {string} no plano {string}")
    public void matriculo(String aluno, String plano) {
        tentar(() -> matricular(aluno, plano));
    }

    @Dado("a matrícula de {string} cancelada")
    public void matriculaCancelada(String aluno) {
        cancelar(aluno);
    }

    @Quando("cancelo a matrícula de {string}")
    public void cancelo(String aluno) {
        tentar(() -> cancelar(aluno));
    }

    @Dado("o convidado {string} incluído para {string}")
    public void convidadoIncluido(String nome, String aluno) {
        operacoes.salvarConvidado(alunos.get(aluno), null, nome);
    }

    @Quando("incluo o convidado {string} para {string}")
    public void incluoConvidado(String nome, String aluno) {
        tentar(() -> operacoes.salvarConvidado(alunos.get(aluno), null, nome));
    }

    @Quando("registro {int} visitas do convidado {string} de {string}")
    public void registroVisitas(int vezes, String nome, String aluno) {
        Long id = convidado(aluno, nome);
        for (int i = 0; i < vezes; i++) tentar(() -> operacoes.registrarVisitaConvidado(alunos.get(aluno), id));
    }

    @Então("o aluno {string} fica cadastrado com o CPF {string}")
    public void alunoCadastradoComCpf(String nome, String cpf) {
        assertThat(erro).isNull();
        assertThat(lendo(() -> repositorio.findById(alunos.get(nome)).orElseThrow().campos.get("cpf"))).isEqualTo(cpf);
    }

    @Então("a operação é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertThat(erro).isEqualTo(mensagem);
    }

    @Então("a matrícula de {string} fica ativa até daqui a {int} dias")
    public void ativaAte(String aluno, int dias) {
        assertThat(erro).isNull();
        String[] estadoEFim = lendo(() -> {
            Registro matricula = ultimaMatricula(aluno);
            return new String[] {matricula.estado, matricula.campos.get("vigenciaAte")};
        });
        assertThat(estadoEFim[0]).isEqualTo("ATIVA");
        assertThat(estadoEFim[1]).isEqualTo(LocalDate.now().plusDays(dias).toString());
    }

    @Então("a matrícula anterior de {string} fica {string}")
    public void anterior(String aluno, String estado) {
        List<Registro> lista = matriculas(aluno);
        assertThat(lista.get(lista.size() - 2).estado).isEqualTo(estado);
    }

    @Então("a matrícula de {string} fica {string}")
    public void matriculaFica(String aluno, String estado) {
        assertThat(erro).isNull();
        assertThat(repositorio.findById(ultimaMatricula(aluno).id).orElseThrow().estado).isEqualTo(estado);
    }

    @Então("{string} tem {int} convidado")
    public void temConvidados(String aluno, int quantidade) {
        assertThat(erro).isNull();
        assertThat(operacoes.consultarConvidados(alunos.get(aluno)).convidados()).hasSize(quantidade);
    }

    @Então("{string} tem {int} visitas no mês")
    public void temVisitas(String aluno, int quantidade) {
        assertThat(operacoes.consultarConvidados(alunos.get(aluno)).visitas()).hasSize(quantidade);
    }
}
