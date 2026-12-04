package br.cesarfit.manutencao.application;

import br.cesarfit.manutencao.domain.*;

/** Ouvinte: bloqueia o equipamento ao abrir a ordem e libera (resolvendo o defeito) ao concluir. */
public class BloqueioDoEquipamento implements OuvinteDaOrdem {
    private final ManutencaoRepository repositorio;

    public BloqueioDoEquipamento(ManutencaoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void aoAbrir(OrdemDeManutencao ordem) {
        Equipamento e = repositorio.equipamento(ordem.equipamentoId()).orElseThrow();
        e.bloquear();
        repositorio.salvar(e);
    }

    @Override
    public void aoConcluir(OrdemDeManutencao ordem) {
        Equipamento e = repositorio.equipamento(ordem.equipamentoId()).orElseThrow();
        e.liberar();
        repositorio.salvar(e);
        repositorio.defeito(ordem.defeitoId()).ifPresent(d -> {
            d.resolver();
            repositorio.salvar(d);
        });
    }
}
