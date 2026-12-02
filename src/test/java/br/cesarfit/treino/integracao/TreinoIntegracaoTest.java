package br.cesarfit.treino.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.application.*;
import br.cesarfit.treino.domain.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso do Treino com os adaptadores reais sobre o banco em memória. */
@SpringBootTest
@Transactional
class TreinoIntegracaoTest {
    @Autowired Repositorio repositorio;
    @Autowired SalvarExercicio salvarExercicio;
    @Autowired ExcluirExercicio excluirExercicio;
    @Autowired SalvarInstrutor salvarInstrutor;
    @Autowired ExcluirInstrutor excluirInstrutor;
    @Autowired CriarFicha criarFicha;
    @Autowired AlterarFicha alterarFicha;
    @Autowired ExcluirFicha excluirFicha;
    @Autowired FichaRepository fichas;
    @Autowired ConsultarTreino consultar;

    Long alunoId;
    Instrutor instrutor;
    Exercicio supino;

    @BeforeEach
    void preparar() {
        Registro aluno = new Registro("aluno", "Alex", 0, null, "ATIVO", "");
        aluno.campos.put("nivelTreino", "Iniciante");
        alunoId = repositorio.save(aluno).id;
        instrutor = salvarInstrutor.executar(null, new InstrutorComando("Carla", "123456-g/pe", "Musculação", null, ""));
        supino = salvarExercicio.executar(null, new ExercicioComando("Supino reto", "Peitoral", "Iniciante", null, "Pegada média"));
    }

    FichaComando comando(String titulo) {
        return new FichaComando(alunoId, titulo, instrutor.id(), "Hipertrofia", null, LocalDate.now(), "8", null,
                List.of(new FichaComando.Item(supino.id(), "A", "3", "10-12", "60", "20", "")), null);
    }

    @Test
    void novaFichaSubstituiAVigenteEPersisteNoFormatoDaTela() {
        Ficha primeira = criarFicha.executar(comando("Treino 1"));
        Ficha segunda = criarFicha.executar(comando("Treino 2"));

        assertThat(fichas.porId(primeira.id())).get().extracting(Ficha::estado).isEqualTo(EstadoFicha.SUBSTITUIDA);
        assertThat(segunda.estado()).isEqualTo(EstadoFicha.VIGENTE);
        Registro gravada = repositorio.findById(segunda.id()).orElseThrow();
        assertThat(gravada.campos).containsEntry("exercicioIds", supino.id().toString())
                .containsEntry("repeticoes_" + supino.id(), "10-12").containsEntry("carga_" + supino.id(), "20")
                .containsEntry("duracao", "8").containsEntry("instrutorId", instrutor.id().toString());

        assertThatThrownBy(() -> excluirFicha.executar(segunda.id())).hasMessageContaining("não pode ser excluída");
        assertThatThrownBy(() -> alterarFicha.executar(primeira.id(), comando("X"))).hasMessageContaining("substituída");
        excluirFicha.executar(primeira.id());
        assertThat(fichas.porId(primeira.id())).isEmpty();
    }

    @Test
    void exercicioENomeUnicoEExclusaoBloqueadaQuandoEmUso() {
        assertThatThrownBy(() -> salvarExercicio.executar(null,
                new ExercicioComando(" supino RETO ", "Peitoral", "Iniciante", null, null)))
                .hasMessageContaining("Já existe um exercício");
        assertThat(salvarExercicio.executar(supino.id(),
                new ExercicioComando("Supino reto", "Peitoral", "Iniciante", null, "Cotovelos a 45°")).detalhes()).isEqualTo("Cotovelos a 45°");
        assertThatThrownBy(() -> salvarExercicio.executar(null,
                new ExercicioComando("Leg press", "Quadríceps", "Iniciante", 999_999L, null)))
                .hasMessageContaining("Equipamento inválido");

        criarFicha.executar(comando("Treino"));
        assertThatThrownBy(() -> excluirExercicio.executar(supino.id())).hasMessageContaining("usado em fichas");
    }

    @Test
    void consultaCalculaVencidaNivelEManutencao() {
        Registro equipamento = new Registro("equipamento", "Leg press", 0, null, "BLOQUEADO", "");
        Long equipamentoId = repositorio.save(equipamento).id;
        Exercicio legPress = salvarExercicio.executar(null,
                new ExercicioComando("Leg press", "Quadríceps", "Avançado", equipamentoId, null));
        LocalDate passado = LocalDate.now().minusWeeks(10);
        Ficha antiga = Ficha.reconstituir(null, alunoId, "Antiga", instrutor.id(), Objetivo.FORCA, null,
                new Vigencia(passado, Duracao.QUATRO_SEMANAS, passado.plusWeeks(4)),
                List.of(new ItemPrescrito(legPress.id(), Divisao.A, 3, Repeticoes.de("10"), 60, null, null)),
                "Acompanhado", EstadoFicha.VIGENTE);
        fichas.salvar(antiga);

        var consultada = consultar.fichas().stream().filter(f -> f.ficha().id().equals(antiga.id())).findFirst().orElseThrow();
        assertThat(consultada.vencida()).isTrue();
        assertThat(consultada.exerciciosAcimaDoNivel()).containsExactly(legPress.id());
        assertThat(consultar.exercicios()).filteredOn(e -> e.exercicio().id().equals(legPress.id()))
                .singleElement().extracting(ConsultarTreino.ExercicioConsultado::equipamentoEmManutencao).isEqualTo(true);
    }

    @Test
    void instrutorInativoMantemFichasMasNaoRecebeNovas() {
        Ficha ficha = criarFicha.executar(comando("Treino"));
        salvarInstrutor.executar(instrutor.id(), new InstrutorComando("Carla", "123456-G/PE", null, null, "INATIVO"));

        assertThat(alterarFicha.executar(ficha.id(), comando("Treino ajustado")).titulo()).isEqualTo("Treino ajustado");
        assertThatThrownBy(() -> criarFicha.executar(comando("Outra"))).hasMessageContaining("está inativo");
        assertThatThrownBy(() -> excluirInstrutor.executar(instrutor.id())).hasMessageContaining("INATIVO");
        assertThatThrownBy(() -> salvarInstrutor.executar(null, new InstrutorComando("Outro", "123456-g/PE", null, null, "")))
                .hasMessageContaining("CREF já cadastrado");
    }
}
