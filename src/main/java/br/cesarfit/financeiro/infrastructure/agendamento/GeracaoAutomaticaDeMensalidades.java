package br.cesarfit.financeiro.infrastructure.agendamento;

import br.cesarfit.financeiro.application.GerarProximasMensalidades;
import br.cesarfit.financeiro.infrastructure.persistence.GeracaoDeMensalidadesJpaEntity;
import br.cesarfit.financeiro.infrastructure.persistence.SpringDataGeracoesDeMensalidades;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Todo dia, de manhã, gera as mensalidades que vencem nos próximos dias para as matrículas ativas.
 * Usa o mesmo caso de uso do botão "Gerar agora"; como quem já tem a mensalidade é pulado,
 * um dia em que o sistema estava desligado é compensado na execução seguinte.
 * Cada geração (automática ou manual) fica registrada, para a tela mostrar quando foi a última.
 */
@Component
public class GeracaoAutomaticaDeMensalidades {
    private static final Logger LOG = LoggerFactory.getLogger(GeracaoAutomaticaDeMensalidades.class);

    public record Execucao(LocalDateTime quando, boolean manual, int geradas, String erro) {
    }

    private final GerarProximasMensalidades gerarProximasMensalidades;
    private final SpringDataGeracoesDeMensalidades registros;
    private final Clock relogio;
    private final boolean habilitada;
    private final String horario;

    public GeracaoAutomaticaDeMensalidades(GerarProximasMensalidades gerarProximasMensalidades,
            SpringDataGeracoesDeMensalidades registros, Clock relogio,
            @Value("${financeiro.geracao-automatica.habilitada:true}") boolean habilitada,
            @Value("${financeiro.geracao-automatica.horario:todo dia às 06:00}") String horario) {
        this.gerarProximasMensalidades = gerarProximasMensalidades;
        this.registros = registros;
        this.relogio = relogio;
        this.habilitada = habilitada;
        this.horario = horario;
    }

    @Scheduled(cron = "${financeiro.geracao-automatica.cron:0 0 6 * * *}", zone = "America/Recife")
    public void executarAgendada() {
        if (habilitada) executar();
    }

    /** Uma execução da rotina; uma falha fica registrada e devolve vazio. */
    public Optional<GerarProximasMensalidades.Resultado> executar() {
        try {
            var r = gerarProximasMensalidades.executar();
            registrar(false, r.geradas().size(), null);
            LOG.info("Geração automática ({} a {}): {} gerada(s), {} já existia(m), {} recusada(s)", r.de(), r.ate(),
                    r.geradas().size(), r.jaExistiam(), r.recusadas().size());
            return Optional.of(r);
        } catch (RuntimeException e) {
            registrar(false, 0, e.getMessage());
            LOG.warn("Geração automática falhou: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /** Botão "Gerar agora": mesma regra da rotina; um erro volta para a tela. */
    public GerarProximasMensalidades.Resultado gerarAgora() {
        var r = gerarProximasMensalidades.executar();
        registrar(true, r.geradas().size(), null);
        return r;
    }

    private void registrar(boolean manual, int geradas, String erro) {
        var e = new GeracaoDeMensalidadesJpaEntity();
        e.quando = LocalDateTime.now(relogio);
        e.manual = manual;
        e.geradas = geradas;
        e.erro = erro == null || erro.length() <= 300 ? erro : erro.substring(0, 300);
        registros.save(e);
    }

    public boolean habilitada() {
        return habilitada;
    }

    public String horario() {
        return horario;
    }

    public Optional<Execucao> ultimaExecucao() {
        return registros.findFirstByOrderByQuandoDescIdDesc()
                .map(e -> new Execucao(e.quando, e.manual, e.geradas, e.erro));
    }
}
