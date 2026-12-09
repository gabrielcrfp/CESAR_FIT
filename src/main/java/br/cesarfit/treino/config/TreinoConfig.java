package br.cesarfit.treino.config;

import br.cesarfit.treino.application.*;
import br.cesarfit.treino.domain.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Monta os casos de uso do Treino com suas portas. */
@Configuration
public class TreinoConfig {
    @Bean
    public SalvarExercicio salvarExercicio(Transacao t, ExercicioRepository e, EquipamentosDoTreino eq) {
        return new SalvarExercicio(t, e, eq);
    }

    @Bean
    public EnviarDemonstracao enviarDemonstracao(MidiasDoTreino m) {
        return new EnviarDemonstracao(m);
    }

    @Bean
    public ExcluirExercicio excluirExercicio(Transacao t, ExercicioRepository e, FichaRepository f) {
        return new ExcluirExercicio(t, e, f);
    }

    @Bean
    public SalvarInstrutor salvarInstrutor(Transacao t, InstrutorRepository i) {
        return new SalvarInstrutor(t, i);
    }

    @Bean
    public ExcluirInstrutor excluirInstrutor(Transacao t, InstrutorRepository i, FichaRepository f,
            SolicitacaoDeFichaRepository s) {
        return new ExcluirInstrutor(t, i, f, s);
    }

    @Bean
    public CriarFicha criarFicha(Transacao t, FichaRepository f, ExercicioRepository e, InstrutorRepository i,
            AlunosDoTreino a) {
        return new CriarFicha(t, f, e, i, a);
    }

    @Bean
    public AlterarFicha alterarFicha(Transacao t, FichaRepository f, ExercicioRepository e, InstrutorRepository i,
            AlunosDoTreino a) {
        return new AlterarFicha(t, f, e, i, a);
    }

    @Bean
    public ConsultarTreino consultarTreino(FichaRepository f, ExercicioRepository e, InstrutorRepository i,
            EquipamentosDoTreino eq, ExecucaoDeTreinoRepository x) {
        return new ConsultarTreino(f, e, i, eq, x);
    }

    @Bean
    public ExcluirFicha excluirFicha(Transacao t, FichaRepository f, ExecucaoDeTreinoRepository x) {
        return new ExcluirFicha(t, f, x);
    }

    @Bean
    public RegistrarTreino registrarTreino(Transacao t, FichaRepository f, ExecucaoDeTreinoRepository x) {
        return new RegistrarTreino(t, f, x);
    }

    @Bean
    public DesfazerRegistroDeTreino desfazerRegistroDeTreino(Transacao t, ExecucaoDeTreinoRepository x) {
        return new DesfazerRegistroDeTreino(t, x);
    }

    @Bean
    public SolicitarFicha solicitarFicha(Transacao t, SolicitacaoDeFichaRepository s, InstrutorRepository i,
            ExercicioRepository e, AlunosDoTreino a) {
        return new SolicitarFicha(t, s, i, e, a);
    }

    @Bean
    public ResponderSolicitacao responderSolicitacao(Transacao t, SolicitacaoDeFichaRepository s, CriarFicha c) {
        return new ResponderSolicitacao(t, s, c);
    }

    @Bean
    public ConsultarTreinosDoAluno consultarTreinosDoAluno(FichaRepository f, ExecucaoDeTreinoRepository x) {
        return new ConsultarTreinosDoAluno(f, x);
    }
}
