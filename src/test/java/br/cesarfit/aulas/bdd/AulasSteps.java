package br.cesarfit.aulas.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.aulas.application.*;
import br.cesarfit.aulas.domain.*;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;

public class AulasSteps {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Autowired private Repositorio repositorio;
    @Autowired private AulasSpringConfig.RelogioFixo relogio;
    @Autowired private SalvarModalidade salvarModalidade;
    @Autowired private SalvarSala salvarSala;
    @Autowired private ExcluirSala excluirSala;
    @Autowired private AgendarAula agendarAula;
    @Autowired private CancelarAula cancelarAula;
    @Autowired private ReservarVaga reservarVaga;
    @Autowired private CancelarReserva cancelarReserva;
    @Autowired private RegistrarPresenca registrarPresenca;
    @Autowired private FecharChamada fecharChamada;
    @Autowired private AulaRepository aulas;
    @Autowired private Transacao transacao;
    @Autowired private br.cesarfit.treino.domain.InstrutorRepository equipe;

    private final Map<String, Long> modalidades = new HashMap<>();
    private final Map<String, Long> salas = new HashMap<>();
    private final Map<String, Long> instrutores = new HashMap<>();
    private final Map<String, Long> planos = new HashMap<>();
    private final Map<String, Long> alunos = new HashMap<>();
    private final Map<String, Long> aulasPorNome = new HashMap<>();
    private RuntimeException erro;

    @Before
    public void limparEstado() {
        modalidades.clear();
        salas.clear();
        instrutores.clear();
        planos.clear();
        alunos.clear();
        aulasPorNome.clear();
        erro = null;
    }

    // ---------- Preparação ----------

    @Dado("que agora é {string}")
    public void agoraE(String dataHora) {
        relogio.ajustar(LocalDateTime.parse(dataHora, DATA_HORA));
    }

    @Dado("a modalidade {string}")
    public void modalidade(String nome) {
        modalidades.put(nome, salvarModalidade.executar(null, new ModalidadeComando(nome, null, "60")).id());
    }

    @Dado("a sala {string} com capacidade para {int} pessoas")
    public void sala(String nome, int capacidade) {
        salas.put(nome, salvarSala.executar(null, new SalaComando(nome, String.valueOf(capacidade), null)).id());
    }

    @Dado("o instrutor {string} com as especialidades {string}")
    public void instrutor(String nome, String especialidades) {
        String cref = String.format("%06d-G/PE", 100000 + instrutores.size());
        var instrutor = br.cesarfit.treino.domain.Instrutor.cadastrar(nome, cref, especialidades, null);
        instrutores.put(nome, equipe.salvar(instrutor).id());
    }

    @Dado("que o instrutor {string} foi inativado")
    public void instrutorInativado(String nome) {
        var instrutor = equipe.porId(instrutores.get(nome)).orElseThrow();
        instrutor.alterar(instrutor.nome(), instrutor.cref().valor(), instrutor.especialidade(), instrutor.telefone(),
                "INATIVO");
        equipe.salvar(instrutor);
    }

    @Dado("o plano {string} com aulas coletivas")
    public void planoComAulas(String nome) {
        plano(nome, "Musculação, cardio e aulas coletivas.");
    }

    @Dado("o plano {string} sem aulas coletivas")
    public void planoSemAulas(String nome) {
        plano(nome, "Musculação e cardio.");
    }

    private void plano(String nome, String descricao) {
        Registro r = new Registro("plano", nome, 100, null, "REGISTRADO", "");
        r.campos.put("descricao", descricao);
        r.campos.put("duracao", "30");
        planos.put(nome, repositorio.save(r).id);
    }

    @Dado("o aluno {string} matriculado no plano {string}")
    public void alunoMatriculado(String nome, String plano) {
        Long id = aluno(nome, "ATIVO");
        matricula(id, plano, LocalDate.of(2027, 12, 31));
    }

    @Dado("o aluno {string} inativo e matriculado no plano {string}")
    public void alunoInativo(String nome, String plano) {
        Long id = aluno(nome, "INATIVO");
        matricula(id, plano, LocalDate.of(2027, 12, 31));
    }

    @Dado("o aluno {string} sem matrícula")
    public void alunoSemMatricula(String nome) {
        aluno(nome, "ATIVO");
    }

    @Dado("o aluno {string} com matrícula do plano {string} vencida em {string}")
    public void alunoComMatriculaVencida(String nome, String plano, String vencimento) {
        Long id = aluno(nome, "ATIVO");
        matricula(id, plano, LocalDate.parse(vencimento, DATA));
    }

    private Long aluno(String nome, String situacao) {
        Registro r = new Registro("aluno", nome, 0, null, situacao, "");
        r.campos.put("situacao", situacao);
        Long id = repositorio.save(r).id;
        alunos.put(nome, id);
        return id;
    }

    private void matricula(Long alunoId, String plano, LocalDate vigenciaAte) {
        Registro m = new Registro("matricula", plano, 100, alunoId, "ATIVA", "Plano " + plano + " até " + vigenciaAte);
        m.campos.put("planoId", String.valueOf(planos.get(plano)));
        m.campos.put("vigenciaAte", vigenciaAte.toString());
        repositorio.save(m);
    }

    @Dado("que a aula {string} de {string} na {string} com {string} em {string} das {string} às {string} com {int} vagas já está agendada")
    public void aulaAgendada(String nome, String modalidade, String sala, String instrutor, String data, String inicio,
            String fim, int vagas) {
        agendar(nome, modalidade, sala, instrutor, data, inicio, fim, vagas);
    }

    @Dado("que {string} reservou a aula {string}")
    public void reservou(String aluno, String aula) {
        reservarVaga.executar(aulasPorNome.get(aula), alunos.get(aluno));
    }

    @Dado("que o gestor cancelou a aula {string}")
    public void gestorCancelou(String aula) {
        cancelarAula.executar(aulasPorNome.get(aula));
    }

    @Dado("que {string} fez check-in")
    public void fezCheckin(String aluno) {
        registrarPresenca.executar(ultimaReserva(aluno).id);
    }

    @Dado("que a chamada da aula {string} foi fechada")
    public void chamadaFechada(String aula) {
        fecharChamada.executar(aulasPorNome.get(aula));
    }

    /** Cria uma aula no dia, reserva para o aluno e fecha a chamada sem check-in: uma falta. */
    @Dado("que {string} ficou com falta numa aula em {string}")
    public void ficouComFalta(String aluno, String data) {
        LocalDateTime antes = relogio.agora();
        LocalDate dia = LocalDate.parse(data, DATA);
        String nome = "Aula de " + data;
        relogio.ajustar(dia.minusDays(1).atTime(8, 0));
        String modalidade = modalidades.keySet().iterator().next();
        String sala = salas.keySet().iterator().next();
        String instrutor = instrutores.keySet().iterator().next();
        agendar(nome, modalidade, sala, instrutor, data, "06:00", "07:00", 10);
        reservarVaga.executar(aulasPorNome.get(nome), alunos.get(aluno));
        relogio.ajustar(dia.atTime(8, 0));
        fecharChamada.executar(aulasPorNome.get(nome));
        relogio.ajustar(antes);
    }

    // ---------- Ações ----------

    @Quando("{string} faz check-in")
    public void fazCheckin(String aluno) {
        Long reservaId = ultimaReserva(aluno).id;
        tentar(() -> registrarPresenca.executar(reservaId));
    }

    @Quando("o gestor fecha a chamada da aula {string}")
    public void gestorFechaChamada(String aula) {
        tentar(() -> fecharChamada.executar(aulasPorNome.get(aula)));
    }

    @Quando("o gestor agenda a aula {string} de {string} na {string} com {string} em {string} das {string} às {string} com {int} vagas")
    public void gestorAgenda(String nome, String modalidade, String sala, String instrutor, String data, String inicio,
            String fim, int vagas) {
        tentar(() -> agendar(nome, modalidade, sala, instrutor, data, inicio, fim, vagas));
    }

    @Quando("o gestor altera a capacidade da aula {string} para {int}")
    public void gestorAlteraCapacidade(String nome, int capacidade) {
        Aula atual = aulas.porId(aulasPorNome.get(nome)).orElseThrow();
        tentar(() -> agendarAula.executar(atual.id(), new AulaComando(atual.nome(), atual.modalidadeId(),
                atual.salaId(), atual.instrutorId(), atual.data(), atual.periodo().inicio(), atual.periodo().fim(),
                String.valueOf(capacidade))));
    }

    @Quando("o gestor cancela a aula {string}")
    public void gestorCancela(String aula) {
        tentar(() -> cancelarAula.executar(aulasPorNome.get(aula)));
    }

    @Quando("o gestor exclui a sala {string}")
    public void gestorExcluiSala(String sala) {
        tentar(() -> excluirSala.executar(salas.get(sala)));
    }

    @Quando("{string} reserva a aula {string}")
    public void reserva(String aluno, String aula) {
        tentar(() -> reservarVaga.executar(aulasPorNome.get(aula), alunos.get(aluno)));
    }

    @Quando("{string} cancela a reserva")
    public void cancela(String aluno) {
        Long reservaId = ultimaReserva(aluno).id;
        tentar(() -> cancelarReserva.executar(reservaId));
    }

    // ---------- Verificações ----------

    @Entao("a aula {string} fica aberta com {int} vaga(s) livre(s)")
    public void aulaAberta(String nome, int vagas) {
        semErro();
        Aula aula = aulaPorNome(nome);
        assertEquals(EstadoAula.ABERTA, aula.estado());
        assertEquals(vagas, aula.vagasLivres());
    }

    @E("a aula {string} tem {int} vaga(s) livre(s)")
    public void vagasLivres(String nome, int vagas) {
        semErro();
        assertEquals(vagas, aulaPorNome(nome).vagasLivres());
    }

    @Entao("a aula {string} fica realizada")
    public void aulaRealizada(String nome) {
        semErro();
        assertEquals(EstadoAula.REALIZADA, aulaPorNome(nome).estado());
    }

    @Entao("a aula {string} fica cancelada")
    public void aulaCancelada(String nome) {
        semErro();
        assertEquals(EstadoAula.CANCELADA, aulaPorNome(nome).estado());
    }

    @Entao("a reserva de {string} fica {string}")
    public void reservaFica(String aluno, String estado) {
        semErro();
        assertEquals(estado, ultimaReserva(aluno).estado);
    }

    @E("{string} está na posição {int} da fila")
    public void posicaoNaFila(String aluno, int posicao) {
        Registro registro = ultimaReserva(aluno);
        Aula aula = aulas.porId(registro.referencia).orElseThrow();
        Reserva reserva = aula.reservas().stream().filter(r -> registro.id.equals(r.id())).findFirst().orElseThrow();
        assertEquals(posicao, aula.posicaoNaFila(reserva));
    }

    @Entao("a operação é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(erro, "Era esperado um erro com a mensagem: " + mensagem);
        assertEquals(mensagem, erro.getMessage());
    }

    // ---------- Apoio ----------

    private void agendar(String nome, String modalidade, String sala, String instrutor, String data, String inicio,
            String fim, int vagas) {
        Aula aula = agendarAula.executar(null, new AulaComando(nome, modalidades.get(modalidade), salas.get(sala),
                instrutores.get(instrutor), LocalDate.parse(data, DATA), LocalTime.parse(inicio), LocalTime.parse(fim),
                String.valueOf(vagas)));
        aulasPorNome.put(nome, aula.id());
    }

    private Aula aulaPorNome(String nome) {
        Long id = aulasPorNome.get(nome);
        assertNotNull(id, "Aula não agendada: " + nome);
        return aulas.porId(id).orElseThrow();
    }

    private Registro ultimaReserva(String aluno) {
        String alunoId = String.valueOf(alunos.get(aluno));
        return repositorio.findByTipoOrderByIdAsc("reserva").stream().filter(r -> alunoId.equals(r.detalhe))
                .max(Comparator.comparing(r -> r.id)).orElseThrow(() -> new AssertionError("Sem reserva de " + aluno));
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
            erro = null;
        } catch (IllegalArgumentException e) {
            erro = e;
        }
    }

    private void semErro() {
        if (erro != null) throw new AssertionError("Operação recusada: " + erro.getMessage());
    }
}
