package br.cesarfit.avaliacao.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.avaliacao.application.AlterarAvaliacao;
import br.cesarfit.avaliacao.application.ConsultarAvaliacoes;
import br.cesarfit.avaliacao.application.RegistrarAvaliacao;
import br.cesarfit.avaliacao.application.RegistrarFeedback;
import br.cesarfit.avaliacao.application.comandos.AlterarAvaliacaoComando;
import br.cesarfit.avaliacao.application.comandos.RegistrarAvaliacaoComando;
import br.cesarfit.avaliacao.application.comandos.RegistrarFeedbackComando;
import br.cesarfit.avaliacao.domain.Feedback;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;

public class FeedbackSteps {
    private static final String TEXTO_ESPERADO = "Manter a dieta e aumentar o cardio";

    @Autowired private EstadoDoCenario estado;
    @Autowired private MetasSteps passosComuns;
    @Autowired private RegistrarAvaliacao registrarAvaliacao;
    @Autowired private AlterarAvaliacao alterarAvaliacao;
    @Autowired private RegistrarFeedback registrarFeedback;
    @Autowired private ConsultarAvaliacoes consultarAvaliacoes;

    @Dado("que existe uma avaliação de {string} para {string}")
    public void avaliacaoExistente(String medida, String aluno) {
        passosComuns.alunoCadastrado(aluno);
        estado.definirAvaliacaoInicial(registrarAvaliacao.executar(new RegistrarAvaliacaoComando(
                estado.alunoId(), medida, "kg", 80.0, LocalDate.now())));
    }

    @Quando("eu registro o feedback {string}")
    public void registrarFeedback(String texto) {
        estado.tentar(() -> registrarFeedback.executar(
                new RegistrarFeedbackComando(estado.avaliacaoInicial().id(), texto)));
    }

    @Quando("eu registro um feedback em branco")
    public void registrarFeedbackEmBranco() {
        registrarFeedback("   ");
    }

    @Quando("eu altero o valor da avaliação inicial para {int} kg")
    public void alterarAvaliacaoInicial(int valor) {
        estado.tentar(() -> alterarAvaliacao.executar(
                new AlterarAvaliacaoComando(estado.meta().avaliacaoInicialId(), (double) valor)));
    }

    @Então("a avaliação fica salva para {string}")
    public void avaliacaoSalva(String aluno) {
        assertThat(estado.erro()).isNull();
        assertThat(consultarAvaliacoes.doAluno(estado.alunos().get(aluno))).singleElement().satisfies(avaliacao -> {
            assertThat(avaliacao.medida().nome()).isEqualTo("Peso");
            assertThat(avaliacao.valor().quantia()).isEqualTo(80);
        });
    }

    @Então("o feedback aparece na avaliação de {string}")
    public void feedbackNaAvaliacao(String medida) {
        assertThat(consultarAvaliacoes.doAluno(estado.alunoId()))
                .filteredOn(avaliacao -> avaliacao.medida().temNome(medida)).singleElement()
                .satisfies(avaliacao -> assertThat(avaliacao.feedbacks())
                        .extracting(Feedback::texto).containsExactly(TEXTO_ESPERADO));
    }
}
