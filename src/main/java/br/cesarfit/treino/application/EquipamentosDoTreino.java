package br.cesarfit.treino.application;

/** Porta para o contexto de Manutenção. */
public interface EquipamentosDoTreino {
    boolean existe(Long id);

    /** Equipamento bloqueado por uma ordem de manutenção aberta. */
    boolean emManutencao(Long id);
}
