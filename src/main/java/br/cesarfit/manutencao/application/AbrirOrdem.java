package br.cesarfit.manutencao.application;

import br.cesarfit.manutencao.domain.*;
import java.util.List;

/** Funcionalidade média (parte 1): abre a ordem, define prioridade e avisa os ouvintes (bloqueio). */
public class AbrirOrdem {
    private final Transacao transacao;
    private final ManutencaoRepository repositorio;
    private final RegraDePrioridade regra;
    private final List<OuvinteDaOrdem> ouvintes;

    public AbrirOrdem(Transacao transacao, ManutencaoRepository repositorio, RegraDePrioridade regra,
            List<OuvinteDaOrdem> ouvintes) {
        this.transacao = transacao;
        this.repositorio = repositorio;
        this.regra = regra;
        this.ouvintes = ouvintes;
    }

    public OrdemDeManutencao executar(Long defeitoId, String responsavel) {
        return transacao.executar(() -> {
            Defeito defeito = repositorio.defeito(defeitoId)
                    .orElseThrow(() -> new RegraDeManutencaoViolada("Defeito não encontrado"));
            OrdemDeManutencao ordem = OrdemDeManutencao.abrir(defeito, responsavel, regra);
            repositorio.salvar(defeito);
            repositorio.salvar(ordem);
            ouvintes.forEach(o -> o.aoAbrir(ordem));
            return ordem;
        });
    }
}
