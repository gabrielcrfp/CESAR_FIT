package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.AlertaRegressaoDecorator;
import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import br.cesarfit.avaliacao.domain.EstadoMeta;
import br.cesarfit.avaliacao.domain.Meta;
import br.cesarfit.avaliacao.domain.MetaRepository;
import br.cesarfit.avaliacao.domain.Progresso;
import br.cesarfit.avaliacao.domain.eventos.MetaAtingida;
import br.cesarfit.avaliacao.domain.eventos.ProgressoRegistrado;
import br.cesarfit.avaliacao.application.comandos.RegistrarProgressoComando;
import java.util.Optional;

public class RegistrarProgresso
        extends ProcessoDeRegistro<RegistrarProgressoComando, RegistrarProgresso.Resultado> {

    /** O alerta só existe quando o progresso caiu em relação ao último registro. */
    public record Resultado(Meta meta, boolean atingiuAgora, Optional<String> alerta) {
    }

    private record Contexto(Meta meta, Avaliacao avaliacao) {
    }

    private final MetaRepository metas;
    private final AvaliacaoRepository avaliacoes;
    private final AlertaRegressaoDecorator calculo;
    private final PublicadorDeEventos eventos;

    public RegistrarProgresso(ExecutorTransacional transacao, MetaRepository metas, AvaliacaoRepository avaliacoes,
            AlertaRegressaoDecorator calculo, PublicadorDeEventos eventos) {
        super(transacao);
        this.metas = metas;
        this.avaliacoes = avaliacoes;
        this.calculo = calculo;
        this.eventos = eventos;
    }

    @Override
    protected void validar(RegistrarProgressoComando comando) {
        if (comando.metaId() == null) throw new ErroDeNegocio("Meta é obrigatória");
        if (comando.avaliacaoId() == null) throw new ErroDeNegocio("Avaliação é obrigatória");
    }

    @Override
    protected Object carregar(RegistrarProgressoComando comando) {
        return new Contexto(
                metas.porId(comando.metaId()).orElseThrow(() -> new ErroDeNegocio("Meta não encontrada")),
                avaliacoes.porId(comando.avaliacaoId())
                        .orElseThrow(() -> new ErroDeNegocio("Avaliação não encontrada")));
    }

    @Override
    protected Resultado aplicarRegra(Object contexto, RegistrarProgressoComando comando) {
        Contexto dados = (Contexto) contexto;
        Meta meta = dados.meta();
        Progresso ultimo = meta.progresso();
        boolean estavaAtiva = meta.estado() == EstadoMeta.ATIVA;
        boolean primeiroRegistro = meta.historico().isEmpty();

        meta.registrarProgresso(dados.avaliacao(), calculo);

        boolean atingiuAgora = estavaAtiva && meta.estado() == EstadoMeta.ATINGIDA;
        Optional<String> alerta = primeiroRegistro ? Optional.empty() : calculo.alerta(ultimo, meta.progresso());
        return new Resultado(meta, atingiuAgora, alerta);
    }

    @Override
    protected void persistir(Resultado resultado) {
        metas.salvar(resultado.meta());
    }

    @Override
    protected void publicarEventos(Resultado resultado) {
        Meta meta = resultado.meta();
        eventos.publicar(new ProgressoRegistrado(meta.id(), meta.progresso().percentual()));
        if (resultado.atingiuAgora()) eventos.publicar(new MetaAtingida(meta.id()));
    }
}
