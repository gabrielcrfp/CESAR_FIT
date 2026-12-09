package br.cesarfit.treino.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Regras do registro de treino e do resumo, sem Spring. */
class ExecucaoDeTreinoTest {
    final LocalDate hoje = LocalDate.of(2026, 12, 9); // quarta-feira
    final LocalDateTime agora = hoje.atTime(18, 30);

    Ficha ficha(LocalDate validade) {
        List<ItemPrescrito> itens = List.of(
                new ItemPrescrito(10L, Divisao.A, 3, Repeticoes.de("10"), 60, 20.0, null),
                new ItemPrescrito(11L, Divisao.B, 3, Repeticoes.de("10"), 60, null, null));
        return Ficha.reconstituir(1L, 7L, "Hipertrofia", 3L, Objetivo.HIPERTROFIA, null,
                new Vigencia(hoje.minusWeeks(2), Duracao.de("8"), validade), itens, EstadoFicha.VIGENTE);
    }

    @Test
    void desfazerSoNoMesmoDiaEPeloProprioAluno() {
        ExecucaoDeTreino e = ExecucaoDeTreino.registrar(ficha(hoje.plusWeeks(6)), 7L, "A",
                List.of(new CargaRealizada(10L, 22.5)), "", List.of(), agora);
        e.garantirQuePodeSerDesfeita(7L, hoje);
        assertThatThrownBy(() -> e.garantirQuePodeSerDesfeita(7L, hoje.plusDays(1))).hasMessageContaining("mesmo dia");
        assertThatThrownBy(() -> e.garantirQuePodeSerDesfeita(8L, hoje)).hasMessageContaining("não encontrado");
    }

    @Test
    void fichaVencidaNaoRecebeRegistro() {
        assertThatThrownBy(() -> ExecucaoDeTreino.registrar(ficha(hoje.minusDays(1)), 7L, "A",
                List.of(new CargaRealizada(10L, 20.0)), null, List.of(), agora)).hasMessageContaining("vencida");
    }

    @Test
    void divisaoInexistenteEExercicioRepetidoSaoRecusados() {
        Ficha f = ficha(hoje.plusWeeks(6));
        assertThatThrownBy(() -> ExecucaoDeTreino.registrar(f, 7L, "C", List.of(new CargaRealizada(10L, 20.0)), null, List.of(), agora))
                .hasMessageContaining("não existe na sua ficha");
        assertThatThrownBy(() -> ExecucaoDeTreino.registrar(f, 7L, "A",
                List.of(new CargaRealizada(10L, 20.0), new CargaRealizada(10L, 25.0)), null, List.of(), agora))
                .hasMessageContaining("repetido");
    }

    @Test
    void resumoContaASemanaESugereAProximaDivisaoEmCiclo() {
        Ficha f = ficha(hoje.plusWeeks(6));
        ExecucaoDeTreino segunda = ExecucaoDeTreino.reconstituir(1L, 7L, 1L, Divisao.A, hoje.minusDays(2),
                hoje.minusDays(2).atTime(7, 0), List.of(), null);
        ExecucaoDeTreino domingoPassado = ExecucaoDeTreino.reconstituir(2L, 7L, 1L, Divisao.B, hoje.minusDays(3),
                hoje.minusDays(3).atTime(7, 0), List.of(), null);
        ExecucaoDeTreino terca = ExecucaoDeTreino.reconstituir(3L, 7L, 1L, Divisao.B, hoje.minusDays(1),
                hoje.minusDays(1).atTime(7, 0), List.of(), null);

        ResumoDosTreinos resumo = ResumoDosTreinos.calcular(f, List.of(terca, segunda, domingoPassado), hoje);

        assertThat(resumo.naSemana()).isEqualTo(2);
        assertThat(resumo.ultimoTreino()).isEqualTo(hoje.minusDays(1));
        assertThat(resumo.proximaDivisao()).isEqualTo(Divisao.A);
        assertThat(ResumoDosTreinos.calcular(f, List.of(), hoje).proximaDivisao()).isEqualTo(Divisao.A);
    }
}
