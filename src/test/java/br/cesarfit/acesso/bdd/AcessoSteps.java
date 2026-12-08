package br.cesarfit.acesso.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.acesso.*;
import br.cesarfit.treino.application.InstrutorComando;
import br.cesarfit.treino.application.SalvarInstrutor;
import io.cucumber.java.Before;
import io.cucumber.java.pt.*;
import io.cucumber.spring.CucumberContextConfiguration;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@CucumberContextConfiguration
@SpringBootTest
public class AcessoSteps {
    @Autowired JdbcTemplate jdbc;
    @Autowired Repositorio repositorio;
    @Autowired SalvarInstrutor salvarInstrutor;
    @Autowired EntrarNoSistema entrar;
    @Autowired CriarPrimeiroAcesso primeiroAcesso;
    @Autowired TrocarSenha trocarSenha;
    @Autowired RedefinirAcesso redefinir;
    @Autowired PedirRedefinicaoDeSenha esqueci;
    @Autowired ResponderPedidoDeRedefinicao responderPedido;

    private final Map<String, Sessao> pessoas = new HashMap<>();
    private final Map<String, String> telefones = new HashMap<>();
    private final Map<String, String> crefs = new HashMap<>();
    private EntrarNoSistema.Entrada entrada;
    private Sessao sessao;
    private String erro;
    private Long ultimoPedido;

    @Before
    public void limpar() {
        jdbc.update("DELETE FROM conta_acesso");
        jdbc.update("DELETE FROM pedido_redefinicao_senha");
        jdbc.update("DELETE FROM carga_realizada");
        jdbc.update("DELETE FROM exercicio_solicitado");
        jdbc.update("DELETE FROM solicitacao_ficha");
        jdbc.update("DELETE FROM execucao_treino");
        jdbc.update("DELETE FROM item_prescrito");
        jdbc.update("DELETE FROM ficha");
        jdbc.update("DELETE FROM instrutor");
        jdbc.update("DELETE FROM registro_campos");
        jdbc.update("DELETE FROM registro");
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
            erro = null;
        } catch (IllegalArgumentException e) {
            erro = e.getMessage();
        }
    }

    @Dado("o aluno {string} com CPF {string} nascido em {string}")
    public void aluno(String nome, String cpf, String nascimento) {
        Registro aluno = new Registro("aluno", nome, 0, null, "ATIVO", "");
        aluno.campos.put("cpf", cpf.replaceAll("[^0-9]", ""));
        aluno.campos.put("nascimento", nascimento);
        pessoas.put(nome, new Sessao(Perfil.ALUNO, repositorio.save(aluno).id, nome));
    }

    @Dado("o professor {string} com CREF {string} e telefone {string}")
    public void professor(String nome, String cref, String telefone) {
        var i = salvarInstrutor.executar(null, new InstrutorComando(nome, cref, null, telefone, ""));
        pessoas.put(nome, new Sessao(Perfil.PROFESSOR, i.id(), nome));
        telefones.put(nome, telefone);
        crefs.put(nome, cref);
    }

    @Dado("o professor {string} fica inativo")
    public void inativo(String nome) {
        salvarInstrutor.executar(pessoas.get(nome).id(),
                new InstrutorComando(nome, crefs.get(nome), null, telefones.get(nome), "INATIVO"));
    }

    @Dado("que {string} já criou a senha {string} confirmando {string}")
    public void jaCriou(String usuario, String senha, String confirmacao) {
        primeiroAcesso.executar(usuario, confirmacao, senha, senha);
    }

    @Quando("entro com {string} e a senha {string}")
    public void entro(String usuario, String senha) {
        tentar(() -> entrada = entrar.executar(usuario, senha));
    }

    @Quando("faço o primeiro acesso de {string} confirmando {string} com a senha {string} repetida {string}")
    public void facoPrimeiroAcesso(String usuario, String confirmacao, String senha, String repeticao) {
        tentar(() -> sessao = primeiroAcesso.executar(usuario, confirmacao, senha, repeticao));
    }

    @Dado("que {string} pediu uma nova senha")
    public void pediu(String usuario) {
        esqueci.executar(usuario);
    }

    @Quando("{string} pede uma nova senha")
    public void pede(String usuario) {
        tentar(() -> esqueci.executar(usuario));
    }

    private ResponderPedidoDeRedefinicao.Pendente pedidoDe(String nome) {
        return responderPedido.pendentes().stream().filter(p -> p.nome().equals(nome)).findFirst().orElseThrow();
    }

    @Quando("a gestão libera o pedido de {string}")
    public void libera(String nome) {
        ultimoPedido = pedidoDe(nome).id();
        tentar(() -> responderPedido.liberar(ultimoPedido));
    }

    @Quando("a gestão recusa o pedido de {string}")
    public void recusa(String nome) {
        ultimoPedido = pedidoDe(nome).id();
        tentar(() -> responderPedido.recusar(ultimoPedido));
    }

    @Quando("a gestão libera de novo o último pedido")
    public void liberaDeNovo() {
        tentar(() -> responderPedido.liberar(ultimoPedido));
    }

    @Então("a gestão vê {int} pedido de nova senha de {string}")
    public void gestaoVe(int quantidade, String nome) {
        assertThat(erro).isNull();
        assertThat(responderPedido.pendentes()).hasSize(quantidade).allMatch(p -> p.nome().equals(nome));
    }

    @Então("a gestão não tem pedidos de nova senha")
    public void semPedidos() {
        assertThat(responderPedido.pendentes()).isEmpty();
    }

    @Quando("{string} troca a senha {string} por {string}")
    public void troca(String nome, String atual, String nova) {
        Sessao pessoa = pessoas.get(nome);
        tentar(() -> trocarSenha.executar(pessoa.perfil(), pessoa.id(), atual, nova, nova));
    }

    @Quando("a gestão redefine o acesso de {string}")
    public void redefine(String nome) {
        Sessao pessoa = pessoas.get(nome);
        tentar(() -> redefinir.executar(pessoa.perfil(), pessoa.id()));
    }

    @Então("devo fazer o primeiro acesso confirmando {string}")
    public void devoFazerPrimeiroAcesso(String confirmacao) {
        assertThat(erro).isNull();
        assertThat(entrada.primeiroAcesso()).isTrue();
        assertThat(entrada.confirmacao()).isEqualTo(confirmacao);
    }

    @Então("entro como {string} {string}")
    public void entroComo(String perfil, String nome) {
        assertThat(erro).isNull();
        assertThat(sessao).isEqualTo(new Sessao(Perfil.valueOf(perfil), pessoas.get(nome).id(), nome));
    }

    @Então("consigo entrar com {string} e a senha {string}")
    public void consigo(String usuario, String senha) {
        assertThat(erro).isNull();
        assertThat(entrar.executar(usuario, senha).sessao()).isNotNull();
    }

    @Então("não consigo entrar com {string} e a senha {string}")
    public void naoConsigo(String usuario, String senha) {
        entro(usuario, senha);
        assertThat(erro).contains("incorretos");
    }

    @Então("vejo o erro de acesso contendo {string}")
    public void vejoErro(String trecho) {
        assertThat(erro).contains(trecho);
    }
}
