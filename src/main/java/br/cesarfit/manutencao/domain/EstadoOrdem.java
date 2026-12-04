package br.cesarfit.manutencao.domain;

/**
 * Padrão State: cada estado decide para onde a ordem pode ir.
 * ABERTA -> EM_ANDAMENTO -> CONCLUIDA
 */
public enum EstadoOrdem {
    ABERTA {
        @Override public EstadoOrdem iniciar() { return EM_ANDAMENTO; }
        @Override public EstadoOrdem concluir() { throw new RegraDeManutencaoViolada("Inicie a ordem antes de concluir"); }
    },
    EM_ANDAMENTO {
        @Override public EstadoOrdem iniciar() { throw new RegraDeManutencaoViolada("Ordem já está em andamento"); }
        @Override public EstadoOrdem concluir() { return CONCLUIDA; }
    },
    CONCLUIDA {
        @Override public EstadoOrdem iniciar() { throw new RegraDeManutencaoViolada("Ordem já concluída"); }
        @Override public EstadoOrdem concluir() { throw new RegraDeManutencaoViolada("Ordem já concluída"); }
    };

    public abstract EstadoOrdem iniciar();
    public abstract EstadoOrdem concluir();
}
