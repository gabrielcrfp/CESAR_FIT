package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import br.cesarfit.avaliacao.domain.Feedback;
import br.cesarfit.avaliacao.domain.eventos.FeedbackRegistrado;
import br.cesarfit.avaliacao.application.comandos.RegistrarFeedbackComando;

public class RegistrarFeedback
        extends ProcessoDeRegistro<RegistrarFeedbackComando, RegistrarFeedback.Resultado> {

    public record Resultado(Avaliacao avaliacao, Feedback feedback) {
    }

    private final AvaliacaoRepository avaliacoes;
    private final PublicadorDeEventos eventos;

    public RegistrarFeedback(ExecutorTransacional transacao, AvaliacaoRepository avaliacoes,
            PublicadorDeEventos eventos) {
        super(transacao);
        this.avaliacoes = avaliacoes;
        this.eventos = eventos;
    }

    @Override
    protected void validar(RegistrarFeedbackComando comando) {
        if (comando.avaliacaoId() == null) throw new ErroDeNegocio("Avaliação é obrigatória");
    }

    @Override
    protected Object carregar(RegistrarFeedbackComando comando) {
        return avaliacoes.porId(comando.avaliacaoId())
                .orElseThrow(() -> new ErroDeNegocio("Avaliação não encontrada"));
    }

    @Override
    protected Resultado aplicarRegra(Object contexto, RegistrarFeedbackComando comando) {
        Avaliacao avaliacao = (Avaliacao) contexto;
        return new Resultado(avaliacao, avaliacao.adicionarFeedback(comando.texto()));
    }

    @Override
    protected void persistir(Resultado resultado) {
        avaliacoes.salvar(resultado.avaliacao());
    }

    @Override
    protected void publicarEventos(Resultado resultado) {
        eventos.publicar(new FeedbackRegistrado(resultado.avaliacao().id(), resultado.feedback().id()));
    }
}
