package br.cesarfit.financeiro.infrastructure.agendamento;

import br.cesarfit.financeiro.application.GerarProximasMensalidades;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;

/**
 * Todo dia, de manhã, gera as mensalidades que vencem nos próximos dias para as matrículas ativas.
 * Usa o mesmo caso de uso do botão "Gerar agora"; como quem já tem a mensalidade é pulado,
 * um dia em que o sistema estava desligado é compensado na execução seguinte.
 */
@Component
public class GeracaoAutomaticaDeMensalidades {
    private static final Logger LOG = LoggerFactory.getLogger(GeracaoAutomaticaDeMensalidades.class);

    public record Execucao(LocalDateTime quando, GerarProximasMensalidades.Resultado resultado, String erro) {
    }

    private final GerarProximasMensalidades gerarProximasMensalidades;
    private final Clock relogio;
    private final boolean habilitada;
    private final String horario;
    private final CronExpression cron;
    private final AtomicReference<Execucao> ultima = new AtomicReference<>();

    public GeracaoAutomaticaDeMensalidades(GerarProximasMensalidades gerarProximasMensalidades, Clock relogio,
            @Value("${financeiro.geracao-automatica.habilitada:true}") boolean habilitada,
            @Value("${financeiro.geracao-automatica.horario:todo dia às 06:00}") String horario,
            @Value("${financeiro.geracao-automatica.cron:0 0 6 * * *}") String cron) {
        this.gerarProximasMensalidades = gerarProximasMensalidades;
        this.relogio = relogio;
        this.habilitada = habilitada;
        this.horario = horario;
        this.cron = CronExpression.parse(cron);
    }

    @Scheduled(cron = "${financeiro.geracao-automatica.cron:0 0 6 * * *}", zone = "America/Recife")
    public void executarAgendada() {
        if (habilitada) executar();
    }

    public Execucao executar() {
        Execucao execucao;
        try {
            var r = gerarProximasMensalidades.executar();
            execucao = new Execucao(LocalDateTime.now(relogio), r, null);
            LOG.info("Geração automática ({} a {}): {} gerada(s), {} já existia(m), {} recusada(s)", r.de(), r.ate(),
                    r.geradas().size(), r.jaExistiam(), r.recusadas().size());
        } catch (RuntimeException e) {
            execucao = new Execucao(LocalDateTime.now(relogio), null, e.getMessage());
            LOG.warn("Geração automática falhou: {}", e.getMessage());
        }
        ultima.set(execucao);
        return execucao;
    }

    public boolean habilitada() {
        return habilitada;
    }

    public String horario() {
        return horario;
    }

    /** Próximo horário em que a rotina vai rodar, no fuso da academia. */
    public LocalDateTime proximaExecucao() {
        ZonedDateTime agora = ZonedDateTime.now(relogio).withZoneSameInstant(ZoneId.of("America/Recife"));
        ZonedDateTime proxima = cron.next(agora);
        return proxima == null ? null : proxima.toLocalDateTime();
    }

    public int antecedenciaEmDias() {
        return gerarProximasMensalidades.antecedenciaEmDias();
    }

    public Optional<Execucao> ultimaExecucao() {
        return Optional.ofNullable(ultima.get());
    }
}
