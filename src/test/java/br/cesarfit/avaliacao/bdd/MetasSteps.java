package br.cesarfit.avaliacao.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.Operacoes;
import br.cesarfit.avaliacao.application.ConsultarMetas;
import br.cesarfit.avaliacao.application.CriarMeta;
import br.cesarfit.avaliacao.application.RegistrarAvaliacao;
import br.cesarfit.avaliacao.application.RegistrarProgresso;
import br.cesarfit.avaliacao.application.comandos.CriarMetaComando;
import br.cesarfit.avaliacao.application.comandos.RegistrarAvaliacaoComando;
import br.cesarfit.avaliacao.application.comandos.RegistrarProgressoComando;
import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.Meta;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;

public class MetasSteps {
    @Autowired private EstadoDoCenario estado;
    @Autowired private Operacoes matriculas;
    @Autowired private RegistrarAvaliacao registrarAvaliacao;
    @Autowired private CriarMeta criarMeta;
    @Autowired private RegistrarProgresso registrarProgresso;
    @Autowired private ConsultarMetas consultarMetas;

    @Dado("que o aluno {string} está cadastrado")
    public void alunoCadastrado(String nome) {
        estado.definirAluno(nome, matriculas.salvar("aluno", nome, 0, null, "", Map.of(
                "cpf", "529.982.247-25", "email", "ana@example.com", "telefone", "81999990000",
                "nascimento", "2000-01-01", "situacao", "ATIVO")).id);
    }

    @Dado("existe uma avaliação inicial de {string} com valor {int} kg")
    public void avaliacaoInicial(String medida, int valor) {
        estado.definirAvaliacaoInicial(registrar(medida, "kg", valor));
    }

    /** Registra uma base própria, posterior à avaliação do Contexto. */
    @Dado("que existe a meta de {string} com valor inicial {int} e alvo {int}")
    public void metaExistente(String medida, int inicial, int alvo) {
        if (estado.alunoId() == null) alunoCadastrado("Ana");
        Avaliacao base = registrar(medida, "kg", inicial);
        estado.definirMeta(criarMeta.executar(
                new CriarMetaComando(estado.alunoId(), medida, (double) alvo, base.id())));
    }

    @Quando("eu crio a meta de {string} com valor alvo {int} kg")
    public void criarMeta(String medida, int alvo) {
        estado.tentar(() -> estado.definirMeta(criarMeta.executar(new CriarMetaComando(
                estado.alunoId(), medida, (double) alvo, estado.avaliacaoInicial().id()))));
    }

    /** Se o cenário já tem meta, a nova avaliação também atualiza o progresso dela. */
    @Quando("eu registro uma avaliação de {string} com valor {int} kg")
    public void registrarAvaliacao(String medida, int valor) {
        estado.tentar(() -> {
            Avaliacao nova = registrar(medida, "kg", valor);
            if (estado.meta() != null) progredir(nova.id());
        });
    }

    @Quando("eu registro um progresso usando uma avaliação anterior à avaliação inicial")
    public void progressoComAvaliacaoAnterior() {
        assertThat(estado.avaliacaoInicial().id()).isLessThan(estado.meta().avaliacaoInicialId());
        estado.tentar(() -> progredir(estado.avaliacaoInicial().id()));
    }

    @Quando("eu registro um progresso de {string} com valor {int}")
    public void progressoDeOutraMedida(String medida, int valor) {
        estado.tentar(() -> progredir(registrar(medida, "%", valor).id()));
    }

    @Então("a meta fica com estado {string}")
    public void metaComEstado(String esperado) {
        assertThat(metaGravada().estado().name()).isEqualTo(esperado);
    }

    @Então("o progresso da meta é {int}%")
    public void progressoDaMeta(int esperado) {
        assertThat(estado.erro()).isNull();
        assertThat(metaGravada().progresso().percentual()).isEqualTo(esperado);
    }

    @Então("vejo a mensagem {string}")
    public void vejoAMensagem(String mensagem) {
        assertThat(estado.erro()).isNotNull().hasMessage(mensagem);
    }

    private Meta metaGravada() {
        return consultarMetas.doAluno(estado.alunoId()).stream()
                .filter(meta -> meta.id().equals(estado.meta().id())).findFirst().orElseThrow();
    }

    private void progredir(Long avaliacaoId) {
        registrarProgresso.executar(new RegistrarProgressoComando(estado.meta().id(), avaliacaoId));
    }

    private Avaliacao registrar(String medida, String unidade, int valor) {
        return registrarAvaliacao.executar(new RegistrarAvaliacaoComando(
                estado.alunoId(), medida, unidade, (double) valor, LocalDate.now()));
    }
}
