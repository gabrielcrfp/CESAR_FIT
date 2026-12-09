package br.cesarfit.aulas.domain;

import java.time.LocalDateTime;

/** Entidade do agregado Aula: a vaga (ou o lugar na fila) de um aluno em uma aula. */
public class Reserva {
    public static final String MOTIVO_AULA_CANCELADA = "Aula cancelada pela academia";
    public static final String MOTIVO_SEM_VAGA = "Ficou na fila: a aula foi realizada sem vaga livre";

    private Long id;
    private final Long alunoId;
    private final String nomeAluno;
    private EstadoReserva estado;
    private final LocalDateTime criadaEm;
    private String motivoCancelamento;

    private Reserva(Long id, Long alunoId, String nomeAluno, EstadoReserva estado, LocalDateTime criadaEm,
            String motivoCancelamento) {
        this.id = id;
        this.alunoId = alunoId;
        this.nomeAluno = nomeAluno;
        this.estado = estado;
        this.criadaEm = criadaEm;
        this.motivoCancelamento = motivoCancelamento;
    }

    static Reserva nova(Long alunoId, String nomeAluno, EstadoReserva estado, LocalDateTime agora) {
        return new Reserva(null, alunoId, nomeAluno, estado, agora, null);
    }

    public static Reserva reconstituir(Long id, Long alunoId, String nomeAluno, EstadoReserva estado,
            LocalDateTime criadaEm, String motivoCancelamento) {
        return new Reserva(id, alunoId, nomeAluno, estado, criadaEm, motivoCancelamento);
    }

    // Cada mudança pergunta ao estado atual para onde ir (padrão State).
    void confirmar() {
        estado = estado.aoConfirmar();
    }

    void cancelar(String motivo) {
        estado = estado.aoCancelar();
        motivoCancelamento = motivo;
    }

    void registrarPresenca() {
        estado = estado.aoRegistrarPresenca();
    }

    void fecharChamada() {
        EstadoReserva antes = estado;
        estado = estado.aoFecharChamada();
        if (antes == EstadoReserva.FILA) motivoCancelamento = MOTIVO_SEM_VAGA;
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public boolean ativa() {
        return estado.ativa();
    }

    public Long id() { return id; }
    public Long alunoId() { return alunoId; }
    public String nomeAluno() { return nomeAluno; }
    public EstadoReserva estado() { return estado; }
    public LocalDateTime criadaEm() { return criadaEm; }
    public String motivoCancelamento() { return motivoCancelamento; }
}
