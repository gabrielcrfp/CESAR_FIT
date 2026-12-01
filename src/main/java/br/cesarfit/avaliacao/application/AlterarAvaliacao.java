package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import br.cesarfit.avaliacao.domain.MetaRepository;
import br.cesarfit.avaliacao.domain.Valor;
import br.cesarfit.avaliacao.application.comandos.AlterarAvaliacaoComando;

/** Altera o valor de uma avaliação, desde que ela não tenha sido usada por meta ou progresso. */
public class AlterarAvaliacao extends ProcessoDeRegistro<AlterarAvaliacaoComando, Avaliacao> {
    private final AvaliacaoRepository avaliacoes;
    private final MetaRepository metas;

    public AlterarAvaliacao(ExecutorTransacional transacao, AvaliacaoRepository avaliacoes, MetaRepository metas) {
        super(transacao);
        this.avaliacoes = avaliacoes;
        this.metas = metas;
    }

    @Override
    protected void validar(AlterarAvaliacaoComando comando) {
        if (comando.avaliacaoId() == null) throw new ErroDeNegocio("Avaliação é obrigatória");
        if (comando.valor() == null) throw new ErroDeNegocio("Dados inválidos");
    }

    @Override
    protected Object carregar(AlterarAvaliacaoComando comando) {
        return avaliacoes.porId(comando.avaliacaoId())
                .orElseThrow(() -> new ErroDeNegocio("Avaliação não encontrada"));
    }

    @Override
    protected Avaliacao aplicarRegra(Object contexto, AlterarAvaliacaoComando comando) {
        Avaliacao avaliacao = (Avaliacao) contexto;
        avaliacao.alterarValor(new Valor(comando.valor()), metas.usaAvaliacao(avaliacao.id()));
        return avaliacao;
    }

    @Override
    protected void persistir(Avaliacao resultado) {
        avaliacoes.salvar(resultado);
    }
}
