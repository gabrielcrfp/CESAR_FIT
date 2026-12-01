package br.cesarfit.avaliacao.web.rest;

import br.cesarfit.avaliacao.application.ConsultarAvaliacoes;
import br.cesarfit.avaliacao.application.RegistrarAvaliacao;
import br.cesarfit.avaliacao.application.RegistrarFeedback;
import br.cesarfit.avaliacao.application.comandos.RegistrarAvaliacaoComando;
import br.cesarfit.avaliacao.application.comandos.RegistrarFeedbackComando;
import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.Feedback;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AvaliacaoController {
    public record NovaAvaliacao(Long alunoId, String medida, String unidade, Double valor, LocalDate data) {
    }

    public record NovoFeedback(String texto) {
    }

    public record FeedbackDto(Long id, String texto) {
        static FeedbackDto de(Feedback feedback) {
            return new FeedbackDto(feedback.id(), feedback.texto());
        }
    }

    public record AvaliacaoDto(Long id, Long alunoId, String medida, String unidade, double valor,
            LocalDate registradaEm, List<FeedbackDto> feedbacks) {
        static AvaliacaoDto de(Avaliacao avaliacao) {
            return new AvaliacaoDto(avaliacao.id(), avaliacao.alunoId(), avaliacao.medida().nome(),
                    avaliacao.medida().unidade(), avaliacao.valor().quantia(), avaliacao.registradaEm(),
                    avaliacao.feedbacks().stream().map(FeedbackDto::de).toList());
        }
    }

    private final RegistrarAvaliacao registrarAvaliacao;
    private final RegistrarFeedback registrarFeedback;
    private final ConsultarAvaliacoes consultarAvaliacoes;

    public AvaliacaoController(RegistrarAvaliacao registrarAvaliacao, RegistrarFeedback registrarFeedback,
            ConsultarAvaliacoes consultarAvaliacoes) {
        this.registrarAvaliacao = registrarAvaliacao;
        this.registrarFeedback = registrarFeedback;
        this.consultarAvaliacoes = consultarAvaliacoes;
    }

    @PostMapping("/api/avaliacoes")
    public AvaliacaoDto registrar(@RequestBody NovaAvaliacao pedido) {
        return AvaliacaoDto.de(registrarAvaliacao.executar(new RegistrarAvaliacaoComando(pedido.alunoId(),
                pedido.medida(), pedido.unidade(), pedido.valor(), pedido.data())));
    }

    @GetMapping("/api/alunos/{id}/avaliacoes")
    public List<AvaliacaoDto> listar(@PathVariable Long id) {
        return consultarAvaliacoes.doAluno(id).stream().map(AvaliacaoDto::de).toList();
    }

    @PostMapping("/api/avaliacoes/{id}/feedbacks")
    public FeedbackDto registrarFeedback(@PathVariable Long id, @RequestBody NovoFeedback pedido) {
        return FeedbackDto.de(registrarFeedback.executar(new RegistrarFeedbackComando(id, pedido.texto())).feedback());
    }
}
