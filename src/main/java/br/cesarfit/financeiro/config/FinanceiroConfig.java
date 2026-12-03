package br.cesarfit.financeiro.config;

import br.cesarfit.financeiro.application.AlterarMensalidade;
import br.cesarfit.financeiro.application.AplicarCupom;
import br.cesarfit.financeiro.application.ConsultarFinanceiro;
import br.cesarfit.financeiro.application.GerarMensalidade;
import br.cesarfit.financeiro.application.GerarProximasMensalidades;
import br.cesarfit.financeiro.application.GerenciarCupons;
import br.cesarfit.financeiro.application.GerenciarDespesas;
import br.cesarfit.financeiro.application.MatriculasPort;
import br.cesarfit.financeiro.application.RegistrarPagamentoDeMensalidade;
import br.cesarfit.financeiro.application.TransacaoFinanceira;
import br.cesarfit.financeiro.application.TrocarPlanoDaCobranca;
import br.cesarfit.financeiro.domain.CupomRepository;
import br.cesarfit.financeiro.domain.DespesaRecorrenteRepository;
import br.cesarfit.financeiro.domain.DespesaRepository;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import br.cesarfit.financeiro.domain.MultaEJurosDeMora;
import br.cesarfit.financeiro.domain.PlanoDeCobrancaRepository;
import br.cesarfit.financeiro.domain.PoliticaDeEncargos;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Monta os casos de uso do financeiro (a aplicação não depende do Spring). */
@Configuration
@EnableScheduling
public class FinanceiroConfig {

    /** Troque aqui a regra de multa e juros; a mensalidade não muda. */
    @Bean
    public PoliticaDeEncargos politicaDeEncargos() {
        return new MultaEJurosDeMora();
    }

    @Bean
    public Clock relogioFinanceiro() {
        return Clock.system(ZoneId.of("America/Recife"));
    }

    @Bean
    public GerarMensalidade gerarMensalidade(TransacaoFinanceira transacao, MensalidadeRepository mensalidades,
            MatriculasPort matriculas, PlanoDeCobrancaRepository planosDeCobranca, Clock relogio) {
        return new GerarMensalidade(transacao, mensalidades, matriculas, planosDeCobranca, relogio);
    }

    @Bean
    public TrocarPlanoDaCobranca trocarPlanoDaCobranca(TransacaoFinanceira transacao,
            PlanoDeCobrancaRepository planosDeCobranca, MatriculasPort matriculas, Clock relogio) {
        return new TrocarPlanoDaCobranca(transacao, planosDeCobranca, matriculas, relogio);
    }

    @Bean
    public GerarProximasMensalidades gerarProximasMensalidades(TransacaoFinanceira transacao,
            GerarMensalidade gerarMensalidade, MensalidadeRepository mensalidades, MatriculasPort matriculas,
            Clock relogio, @Value("${financeiro.geracao-automatica.antecedencia-dias:7}") int antecedenciaEmDias) {
        return new GerarProximasMensalidades(transacao, gerarMensalidade, mensalidades, matriculas, relogio,
                antecedenciaEmDias);
    }

    @Bean
    public RegistrarPagamentoDeMensalidade registrarPagamentoDeMensalidade(TransacaoFinanceira transacao,
            MensalidadeRepository mensalidades, PoliticaDeEncargos politica, Clock relogio) {
        return new RegistrarPagamentoDeMensalidade(transacao, mensalidades, politica, relogio);
    }

    @Bean
    public AlterarMensalidade alterarMensalidade(TransacaoFinanceira transacao, MensalidadeRepository mensalidades,
            Clock relogio) {
        return new AlterarMensalidade(transacao, mensalidades, relogio);
    }

    @Bean
    public AplicarCupom aplicarCupom(TransacaoFinanceira transacao, MensalidadeRepository mensalidades,
            CupomRepository cupons, Clock relogio) {
        return new AplicarCupom(transacao, mensalidades, cupons, relogio);
    }

    @Bean
    public GerenciarCupons gerenciarCupons(TransacaoFinanceira transacao, CupomRepository cupons, Clock relogio) {
        return new GerenciarCupons(transacao, cupons, relogio);
    }

    @Bean
    public GerenciarDespesas gerenciarDespesas(TransacaoFinanceira transacao, DespesaRepository despesas,
            DespesaRecorrenteRepository recorrentes, Clock relogio) {
        return new GerenciarDespesas(transacao, despesas, recorrentes, relogio);
    }

    @Bean
    public ConsultarFinanceiro consultarFinanceiro(MensalidadeRepository mensalidades, DespesaRepository despesas,
            MatriculasPort matriculas, PlanoDeCobrancaRepository planosDeCobranca, PoliticaDeEncargos politica,
            Clock relogio) {
        return new ConsultarFinanceiro(mensalidades, despesas, matriculas, planosDeCobranca, politica, relogio);
    }
}
