package br.cesarfit.financeiro.infrastructure.agendamento;

import br.cesarfit.financeiro.application.GerenciarDespesas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Todo dia, junto com a geração das mensalidades, lança as despesas que se repetem com valor fixo
 * (aluguel, salário, parcelas) cujo dia já chegou. As de valor variável esperam o valor da conta.
 */
@Component
public class LancamentoAutomaticoDeDespesas {
    private static final Logger LOG = LoggerFactory.getLogger(LancamentoAutomaticoDeDespesas.class);

    private final GerenciarDespesas despesas;
    private final boolean habilitado;

    public LancamentoAutomaticoDeDespesas(GerenciarDespesas despesas,
            @Value("${financeiro.geracao-automatica.habilitada:true}") boolean habilitado) {
        this.despesas = despesas;
        this.habilitado = habilitado;
    }

    @Scheduled(cron = "${financeiro.geracao-automatica.cron:0 0 6 * * *}", zone = "America/Recife")
    public void executarAgendado() {
        if (!habilitado) return;
        try {
            int lancadas = despesas.lancarFixasDoDia().size();
            LOG.info("Despesas que se repetem: {} lançada(s) hoje", lancadas);
        } catch (RuntimeException e) {
            LOG.warn("Lançamento automático de despesas falhou: {}", e.getMessage());
        }
    }
}
