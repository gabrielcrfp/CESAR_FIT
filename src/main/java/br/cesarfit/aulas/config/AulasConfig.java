package br.cesarfit.aulas.config;

import br.cesarfit.aulas.application.*;
import br.cesarfit.aulas.domain.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Monta os casos de uso de Aulas com suas portas. */
@Configuration
public class AulasConfig {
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
    public CancelarAula cancelarAula(Transacao t, AulaRepository a, Relogio r) {
        return new CancelarAula(t, a, r);
    }

    @Bean
    public ReservarVaga reservarVaga(Transacao t, AulaRepository a, AlunosDasAulas al, InstrutoresDasAulas i,
            Relogio r) {
        return new ReservarVaga(t, a, al, i, r);
    }

    @Bean
    public CancelarReserva cancelarReserva(Transacao t, AulaRepository a, Relogio r) {
        return new CancelarReserva(t, a, r);
    }

    @Bean
    public ConsultarAulas consultarAulas(AulaRepository a, ModalidadeRepository m, SalaRepository s,
            InstrutoresDasAulas i, Relogio r) {
        return new ConsultarAulas(a, m, s, i, r);
    }
}
