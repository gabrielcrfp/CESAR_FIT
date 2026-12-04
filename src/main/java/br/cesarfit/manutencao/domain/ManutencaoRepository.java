package br.cesarfit.manutencao.domain;

import java.util.List;
import java.util.Optional;

/** Porta de persistência do contexto de Manutenção. */
public interface ManutencaoRepository {
    Optional<Equipamento> equipamento(Long id);
    List<Equipamento> equipamentos();
    Equipamento salvar(Equipamento equipamento);
    boolean patrimonioEmUso(String patrimonio, Long ignorarId);
    boolean equipamentoTemHistorico(Long id);
    void excluirEquipamento(Long id);

    Optional<Defeito> defeito(Long id);
    List<Defeito> defeitos();
    Defeito salvar(Defeito defeito);

    Optional<OrdemDeManutencao> ordem(Long id);
    List<OrdemDeManutencao> ordens();
    OrdemDeManutencao salvar(OrdemDeManutencao ordem);
}
