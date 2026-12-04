package br.cesarfit.manutencao.application;

import br.cesarfit.manutencao.domain.*;
import java.util.List;

/**
 * Padrão Template Method: o roteiro (carregar, aplicar, salvar, avisar) é sempre o mesmo;
 * cada ação só implementa {@link #aplicar}.
 */
public abstract class AcaoNaOrdem {
    private final Transacao transacao;
    private final ManutencaoRepository repositorio;
    protected final List<OuvinteDaOrdem> ouvintes;

    protected AcaoNaOrdem(Transacao transacao, ManutencaoRepository repositorio, List<OuvinteDaOrdem> ouvintes) {
        this.transacao = transacao;
        this.repositorio = repositorio;
        this.ouvintes = ouvintes;
    }

    public final OrdemDeManutencao executar(Long ordemId, String texto) {
        return transacao.executar(() -> {
            OrdemDeManutencao ordem = repositorio.ordem(ordemId)
                    .orElseThrow(() -> new RegraDeManutencaoViolada("Ordem não encontrada"));
            aplicar(ordem, texto);
            repositorio.salvar(ordem);
            depois(ordem);
            return ordem;
        });
    }

    protected abstract void aplicar(OrdemDeManutencao ordem, String texto);

    protected void depois(OrdemDeManutencao ordem) {}

    public static class Iniciar extends AcaoNaOrdem {
        public Iniciar(Transacao t, ManutencaoRepository r, List<OuvinteDaOrdem> o) { super(t, r, o); }
        @Override protected void aplicar(OrdemDeManutencao ordem, String texto) { ordem.iniciar(); }
    }

    public static class RegistrarIntervencao extends AcaoNaOrdem {
        public RegistrarIntervencao(Transacao t, ManutencaoRepository r, List<OuvinteDaOrdem> o) { super(t, r, o); }
        @Override protected void aplicar(OrdemDeManutencao ordem, String texto) { ordem.registrarIntervencao(texto); }
    }

    public static class Concluir extends AcaoNaOrdem {
        public Concluir(Transacao t, ManutencaoRepository r, List<OuvinteDaOrdem> o) { super(t, r, o); }
        @Override protected void aplicar(OrdemDeManutencao ordem, String texto) { ordem.concluir(); }
        @Override protected void depois(OrdemDeManutencao ordem) { ouvintes.forEach(o -> o.aoConcluir(ordem)); }
    }
}
