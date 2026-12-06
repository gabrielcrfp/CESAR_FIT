package br.cesarfit;

/** Permite a outros contextos impedir a exclusão de um equipamento que ainda é usado neles. */
public interface VinculosDeEquipamento {
    boolean existemPara(Long equipamentoId);
}
