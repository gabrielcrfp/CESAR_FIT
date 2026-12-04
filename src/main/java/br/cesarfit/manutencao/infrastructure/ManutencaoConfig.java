package br.cesarfit.manutencao.infrastructure;

import br.cesarfit.manutencao.application.*;
import br.cesarfit.manutencao.domain.*;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Monta os casos de uso (que não dependem do Spring). */
@Configuration
public class ManutencaoConfig {
    @Bean RegraDePrioridade regraDePrioridade() { return new PrioridadePorGravidade(); }

    @Bean List<OuvinteDaOrdem> ouvintesDaOrdem(ManutencaoRepository r) { return List.of(new BloqueioDoEquipamento(r)); }

    @Bean GerenciarEquipamentos gerenciarEquipamentos(Transacao t, ManutencaoRepository r) { return new GerenciarEquipamentos(t, r); }
    @Bean RegistrarDefeito registrarDefeito(Transacao t, ManutencaoRepository r) { return new RegistrarDefeito(t, r); }
    @Bean ConsultarManutencao consultarManutencao(ManutencaoRepository r) { return new ConsultarManutencao(r); }

    @Bean AbrirOrdem abrirOrdem(Transacao t, ManutencaoRepository r, RegraDePrioridade p, List<OuvinteDaOrdem> o) {
        return new AbrirOrdem(t, r, p, o);
    }
    @Bean AcaoNaOrdem.Iniciar iniciarOrdem(Transacao t, ManutencaoRepository r, List<OuvinteDaOrdem> o) { return new AcaoNaOrdem.Iniciar(t, r, o); }
    @Bean AcaoNaOrdem.RegistrarIntervencao registrarIntervencao(Transacao t, ManutencaoRepository r, List<OuvinteDaOrdem> o) { return new AcaoNaOrdem.RegistrarIntervencao(t, r, o); }
    @Bean AcaoNaOrdem.Concluir concluirOrdem(Transacao t, ManutencaoRepository r, List<OuvinteDaOrdem> o) { return new AcaoNaOrdem.Concluir(t, r, o); }
}
