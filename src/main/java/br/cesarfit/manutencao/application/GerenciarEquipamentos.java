package br.cesarfit.manutencao.application;

import br.cesarfit.manutencao.domain.*;

/** Funcionalidade baixa: cadastrar, editar e excluir equipamentos. */
public class GerenciarEquipamentos {
    private final Transacao transacao;
    private final ManutencaoRepository repositorio;

    public GerenciarEquipamentos(Transacao transacao, ManutencaoRepository repositorio) {
        this.transacao = transacao;
        this.repositorio = repositorio;
    }

    public Equipamento salvar(Long id, String nome, String patrimonio, String local) {
        return transacao.executar(() -> {
            Equipamento.Situacao situacao = Equipamento.Situacao.DISPONIVEL;
            if (id != null) situacao = obter(id).situacao();
            if (repositorio.patrimonioEmUso(patrimonio == null ? "" : patrimonio.trim(), id))
                throw new RegraDeManutencaoViolada("Patrimônio já cadastrado");
            return repositorio.salvar(new Equipamento(id, nome, patrimonio, local, situacao));
        });
    }

    public void excluir(Long id) {
        transacao.executar(() -> {
            obter(id);
            if (repositorio.equipamentoTemHistorico(id))
                throw new RegraDeManutencaoViolada("Equipamento com defeitos, ordens ou exercícios não pode ser excluído");
            repositorio.excluirEquipamento(id);
            return null;
        });
    }

    private Equipamento obter(Long id) {
        return repositorio.equipamento(id).orElseThrow(() -> new RegraDeManutencaoViolada("Equipamento não encontrado"));
    }
}
