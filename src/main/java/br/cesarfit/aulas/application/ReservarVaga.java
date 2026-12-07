package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Reserva uma vaga para o aluno. Confere, nesta ordem:
 * aluno ativo, matrícula vigente, plano com aulas coletivas, bloqueio por faltas (padrão Strategy),
 * aula aberta e não iniciada,
 * instrutor da aula ainda ativo, reserva duplicada e choque com outra reserva do aluno.
 * Com vaga, a reserva é confirmada; sem vaga, o aluno entra na fila de espera.
 */
public class ReservarVaga {
    private final Transacao transacao;
    private final AulaRepository aulas;
    private final AlunosDasAulas alunos;
    private final InstrutoresDasAulas instrutores;
    private final Relogio relogio;
    private final PoliticaDeFaltas politicaDeFaltas;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ReservarVaga(Transacao transacao, AulaRepository aulas, AlunosDasAulas alunos,
            InstrutoresDasAulas instrutores, Relogio relogio, PoliticaDeFaltas politicaDeFaltas) {
        this.transacao = transacao;
        this.aulas = aulas;
        this.alunos = alunos;
        this.instrutores = instrutores;
        this.relogio = relogio;
        this.politicaDeFaltas = politicaDeFaltas;
    }

    /** Reserva criada, a aula (com as vagas atualizadas) e a posição na fila (0 se confirmada). */
    public record Resultado(Reserva reserva, Aula aula, int posicaoNaFila) {}

    public Resultado executar(Long aulaId, Long alunoId) {
        return transacao.executar(() -> {
            var agora = relogio.agora();
            if (alunoId == null) throw new RegraDeAulaViolada("Selecione o aluno");
            if (aulaId == null) throw new RegraDeAulaViolada("Selecione a aula");
            AlunosDasAulas.Aluno aluno = alunos.porId(alunoId)
                    .orElseThrow(() -> new RegraDeAulaViolada("Aluno não encontrado"));
            if (!aluno.ativo()) throw new RegraDeAulaViolada(aluno.nome() + " está inativo e não pode reservar aulas");
            if (!aluno.matriculaVigente()) {
                throw new RegraDeAulaViolada(aluno.nome() + " não tem matrícula vigente");
            }
            if (!aluno.planoIncluiAulas()) {
                throw new RegraDeAulaViolada("O plano " + (aluno.plano() == null ? "" : aluno.plano() + " ")
                        + "de " + aluno.nome() + " não inclui aulas coletivas");
            }
            List<java.time.LocalDate> faltas = aulas.todas().stream().flatMap(a -> a.faltasDo(alunoId).stream()).toList();
            politicaDeFaltas.liberadoEm(faltas, agora.toLocalDate()).ifPresent(liberacao -> {
                throw new RegraDeAulaViolada(aluno.nome() + " está com as reservas bloqueadas por "
                        + politicaDeFaltas.descricao() + ". Pode voltar a reservar em " + DATA.format(liberacao));
            });
            Aula aula = aulas.porId(aulaId).orElseThrow(() -> new RegraDeAulaViolada("Aula não encontrada"));
            aula.validarReservasAbertas(agora);
            boolean instrutorAtivo = aula.instrutorId() == null
                    || instrutores.porId(aula.instrutorId()).map(InstrutoresDasAulas.Instrutor::ativo).orElse(false);
            if (!instrutorAtivo) {
                throw new RegraDeAulaViolada("O instrutor desta aula está inativo; as reservas estão encerradas");
            }
            if (aula.reservaAtivaDo(alunoId).isEmpty()) {
                GradeDeAulas.verificarAgendaDoAluno(aula, alunoId, aluno.nome(), aulas.doDia(aula.data()));
            }
            Reserva reserva = aula.reservar(alunoId, aluno.nome(), agora);
            Aula salva = aulas.salvar(aula);
            return new Resultado(reserva, salva, reserva.estado() == EstadoReserva.FILA ? salva.posicaoNaFila(reserva) : 0);
        });
    }
}
