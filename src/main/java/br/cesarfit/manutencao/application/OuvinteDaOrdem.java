package br.cesarfit.manutencao.application;

import br.cesarfit.manutencao.domain.OrdemDeManutencao;

/** Padrão Observer: quem quer reagir quando uma ordem abre ou conclui. */
public interface OuvinteDaOrdem {
    default void aoAbrir(OrdemDeManutencao ordem) {}
    default void aoConcluir(OrdemDeManutencao ordem) {}
}
