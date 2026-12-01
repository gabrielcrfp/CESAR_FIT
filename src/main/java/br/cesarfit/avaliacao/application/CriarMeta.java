package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import br.cesarfit.avaliacao.domain.Meta;
import br.cesarfit.avaliacao.domain.MetaRepository;
import br.cesarfit.avaliacao.domain.eventos.MetaCriada;
import br.cesarfit.avaliacao.application.comandos.CriarMetaComando;

public class CriarMeta extends ProcessoDeRegistro<CriarMetaComando, Meta> {
    private final MetaRepository metas;
    private final AvaliacaoRepository avaliacoes;
    private final AlunosPort alunos;
    private final PublicadorDeEventos eventos;

    public CriarMeta(ExecutorTransacional transacao, MetaRepository metas, AvaliacaoRepository avaliacoes,
            AlunosPort alunos, PublicadorDeEventos eventos) {
        super(transacao);
        this.metas = metas;
        this.avaliacoes = avaliacoes;
        this.alunos = alunos;
        this.eventos = eventos;
    }

    @Override
    protected void validar(CriarMetaComando comando) {
        if (comando.alunoId() == null) throw new ErroDeNegocio("Aluno é obrigatório");
        if (comando.valorAlvo() == null) throw new ErroDeNegocio("O valor alvo deve ser maior que zero");
        if (comando.avaliacaoInicialId() == null) throw new ErroDeNegocio("Avaliação inicial é obrigatória");
    }

    @Override
    protected Object carregar(CriarMetaComando comando) {
        alunos.confirmar(comando.alunoId());
        return avaliacoes.porId(comando.avaliacaoInicialId())
                .orElseThrow(() -> new ErroDeNegocio("Avaliação não encontrada"));
    }

    @Override
    protected Meta aplicarRegra(Object contexto, CriarMetaComando comando) {
        return Meta.criar(comando.alunoId(), comando.medida(), comando.valorAlvo(), (Avaliacao) contexto);
    }

    @Override
    protected void persistir(Meta resultado) {
        metas.salvar(resultado);
    }

    @Override
    protected void publicarEventos(Meta resultado) {
        eventos.publicar(new MetaCriada(resultado.id()));
    }
}
