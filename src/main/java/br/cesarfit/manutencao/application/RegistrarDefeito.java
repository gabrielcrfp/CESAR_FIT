package br.cesarfit.manutencao.application;

import br.cesarfit.manutencao.domain.*;

/** Funcionalidade baixa: registrar um defeito em um equipamento existente. */
public class RegistrarDefeito {
    private final Transacao transacao;
    private final ManutencaoRepository repositorio;

    public RegistrarDefeito(Transacao transacao, ManutencaoRepository repositorio) {
        this.transacao = transacao;
        this.repositorio = repositorio;
    }

    public Defeito executar(Long equipamentoId, String descricao, String gravidade) {
        return transacao.executar(() -> {
            if (equipamentoId == null || repositorio.equipamento(equipamentoId).isEmpty())
                throw new RegraDeManutencaoViolada("Equipamento não encontrado");
            return repositorio.salvar(new Defeito(null, equipamentoId, descricao, Gravidade.de(gravidade), null));
        });
    }
}
