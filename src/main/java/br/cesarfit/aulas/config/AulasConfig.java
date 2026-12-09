package br.cesarfit.aulas.config;

import br.cesarfit.aulas.application.*;
import br.cesarfit.aulas.domain.*;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Monta os casos de uso de Aulas com suas portas, políticas (Strategy) e ouvintes (Observer). */
@Configuration
public class AulasConfig {
    @Bean
    public PoliticaDeCancelamento politicaDeCancelamento() {
        return PrazoAntesDoInicio.PADRAO;
    }

    @Bean
    public PoliticaDeFaltas politicaDeFaltas() {
        return LimiteDeFaltasNoPeriodo.PADRAO;
    }

    /** Ouvinte da aula (Observer). Os casos de uso recebem todos os ouvintes registrados. */
    @Bean
    public OuvinteDaAula cancelamentoDasReservas() {
        return new CancelamentoDasReservas();
    }

    @Bean
    public RegistrarPresenca registrarPresenca(Transacao t, AulaRepository a, Relogio r) {
        return new RegistrarPresenca(t, a, r);
    }

    @Bean
    public FecharChamada fecharChamada(Transacao t, AulaRepository a, Relogio r, List<OuvinteDaAula> ouvintes) {
        return new FecharChamada(t, a, r, ouvintes);
    }

    @Bean
    public SalvarModalidade salvarModalidade(Transacao t, ModalidadeRepository m) {
        return new SalvarModalidade(t, m);
    }

    @Bean
    public ExcluirModalidade excluirModalidade(Transacao t, ModalidadeRepository m, AulaRepository a) {
        return new ExcluirModalidade(t, m, a);
    }

    @Bean
    public SalvarSala salvarSala(Transacao t, SalaRepository s, AulaRepository a, Relogio r) {
        return new SalvarSala(t, s, a, r);
    }

    @Bean
    public ExcluirSala excluirSala(Transacao t, SalaRepository s, AulaRepository a) {
        return new ExcluirSala(t, s, a);
    }

    @Bean
    public AgendarAula agendarAula(Transacao t, AulaRepository a, ModalidadeRepository m, SalaRepository s,
            InstrutoresDasAulas i, Relogio r) {
        return new AgendarAula(t, a, m, s, i, r);
    }

    @Bean
    public CancelarAula cancelarAula(Transacao t, AulaRepository a, Relogio r, List<OuvinteDaAula> ouvintes) {
        return new CancelarAula(t, a, r, ouvintes);
    }

    @Bean
    public ReservarVaga reservarVaga(Transacao t, AulaRepository a, AlunosDasAulas al, InstrutoresDasAulas i,
            Relogio r, PoliticaDeFaltas f) {
        return new ReservarVaga(t, a, al, i, r, f);
    }

    @Bean
    public CancelarReserva cancelarReserva(Transacao t, AulaRepository a, Relogio r, PoliticaDeCancelamento p) {
        return new CancelarReserva(t, a, r, p);
    }

    @Bean
    public ConsultarAulas consultarAulas(AulaRepository a, ModalidadeRepository m, SalaRepository s,
            InstrutoresDasAulas i, Relogio r, PoliticaDeCancelamento p) {
        return new ConsultarAulas(a, m, s, i, r, p);
    }
}
