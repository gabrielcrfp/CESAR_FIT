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
    public ExcluirInstrutor excluirInstrutor(Transacao t, InstrutorRepository i, FichaRepository f) {
        return new ExcluirInstrutor(t, i, f);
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
            EquipamentosDoTreino eq) {
        return new ConsultarTreino(f, e, i, eq);
    }

    @Bean
    public ExcluirFicha excluirFicha(Transacao t, FichaRepository f) {
        return new ExcluirFicha(t, f);
    }
}
