package br.cesarfit.aulas.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Raiz do agregado: uma aula coletiva agendada (modalidade, sala, instrutor, data, horário e vagas)
 * com as reservas dos alunos. As regras de vaga, fila de espera, prazos e cancelamento ficam aqui.
 */
public class Aula {
    /** Antecedência, antes do início, a partir da qual o check-in fica liberado. */
    public static final int CHECKIN_ANTECEDENCIA_MINUTOS = 15;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Long id;
    private String nome;
    private Long modalidadeId;
    private Long salaId;
    private Long instrutorId;
    private LocalDate data;
    private PeriodoAula periodo;
    private int capacidade;
    private EstadoAula estado;
    private final List<Reserva> reservas = new ArrayList<>();

    private Aula(Long id) {
        this.id = id;
    }

    public static Aula agendar(DadosDaAula dados, LocalDateTime agora) {
        Aula aula = new Aula(null);
        aula.estado = EstadoAula.ABERTA;
        aula.aplicar(dados, agora);
        return aula;
    }

    /** Altera os dados da aula. A capacidade não pode ficar abaixo das vagas já confirmadas. */
    public void alterar(DadosDaAula dados, LocalDateTime agora) {
        if (estado == EstadoAula.CANCELADA) throw new RegraDeAulaViolada("Uma aula cancelada não pode ser alterada");
        if (estado == EstadoAula.REALIZADA) throw new RegraDeAulaViolada("Uma aula já realizada não pode ser alterada");
        if (temHorario() && iniciada(agora)) throw new RegraDeAulaViolada("Uma aula que já começou não pode ser alterada");
        int confirmadas = confirmadas().size();
        if (dados.capacidade() < confirmadas) {
            throw new RegraDeAulaViolada("A capacidade não pode ficar abaixo das " + confirmadas
                    + " vagas já confirmadas");
        }
        aplicar(dados, agora);
        promoverFila();
    }

    private void aplicar(DadosDaAula d, LocalDateTime agora) {
        if (Texto.vazio(d.nome())) throw new RegraDeAulaViolada("Informe o nome da aula");
        if (d.modalidadeId() == null) throw new RegraDeAulaViolada("Selecione a modalidade da aula");
        if (d.salaId() == null) throw new RegraDeAulaViolada("Selecione a sala da aula");
        if (d.instrutorId() == null) throw new RegraDeAulaViolada("Selecione o instrutor da aula");
        if (d.data() == null) throw new RegraDeAulaViolada("Informe a data da aula");
        if (d.periodo() == null) throw new RegraDeAulaViolada("Informe o horário de início e de término da aula");
        if (d.capacidade() < 1) throw new RegraDeAulaViolada("A capacidade deve ser um número inteiro maior que zero");
        if (d.capacidade() > d.capacidadeDaSala()) {
            throw new RegraDeAulaViolada("A capacidade não pode passar do limite da sala (" + d.capacidadeDaSala()
                    + " pessoas)");
        }
        if (!LocalDateTime.of(d.data(), d.periodo().inicio()).isAfter(agora)) {
            throw new RegraDeAulaViolada("A aula precisa ser agendada para uma data e horário futuros");
        }
        this.nome = Texto.limpo(d.nome());
        this.modalidadeId = d.modalidadeId();
        this.salaId = d.salaId();
        this.instrutorId = d.instrutorId();
        this.data = d.data();
        this.periodo = d.periodo();
        this.capacidade = d.capacidade();
    }

    /**
     * A academia cancela a aula. As reservas são canceladas pelos ouvintes da aula
     * (padrão Observer, ver {@link CancelamentoDasReservas}), avisados pelo caso de uso.
     */
    public void cancelar(LocalDateTime agora) {
        if (estado == EstadoAula.CANCELADA) throw new RegraDeAulaViolada("A aula já está cancelada");
        if (estado == EstadoAula.REALIZADA) throw new RegraDeAulaViolada("Uma aula já realizada não pode ser cancelada");
        if (temHorario() && iniciada(agora)) throw new RegraDeAulaViolada("Uma aula que já começou não pode ser cancelada");
        estado = EstadoAula.CANCELADA;
    }

    /** Cancela todas as reservas ativas (vagas e fila), registrando o motivo. */
    public int cancelarReservasAtivas(String motivo) {
        int canceladas = 0;
        for (Reserva reserva : reservas) {
            if (reserva.estado() == EstadoReserva.CONFIRMADA || reserva.estado() == EstadoReserva.FILA) {
                reserva.cancelar(motivo);
                canceladas++;
            }
        }
        return canceladas;
    }

    /**
     * Check-in do aluno: liberado de 15 minutos antes do início até a chamada ser fechada.
     * Só quem tem vaga confirmada faz check-in (o estado da reserva confere).
     */
    public Reserva registrarPresenca(Long reservaId, LocalDateTime agora) {
        Reserva reserva = reserva(reservaId);
        if (estado == EstadoAula.CANCELADA) throw new RegraDeAulaViolada("Esta aula foi cancelada");
        if (estado == EstadoAula.REALIZADA) throw new RegraDeAulaViolada("A chamada desta aula já foi fechada");
        if (!temHorario()) throw new RegraDeAulaViolada("Esta aula não tem data e horário definidos");
        if (agora.isBefore(inicio().minusMinutes(CHECKIN_ANTECEDENCIA_MINUTOS))) {
            throw new RegraDeAulaViolada("O check-in só abre " + CHECKIN_ANTECEDENCIA_MINUTOS
                    + " minutos antes do início da aula");
        }
        reserva.registrarPresenca();
        return reserva;
    }

    /** O check-in está aberto agora? (usado pela tela para mostrar o botão) */
    public boolean checkinAberto(LocalDateTime agora) {
        return estado == EstadoAula.ABERTA && temHorario()
                && !agora.isBefore(inicio().minusMinutes(CHECKIN_ANTECEDENCIA_MINUTOS));
    }

    /**
     * Fecha a chamada depois que a aula começa: quem tinha vaga confirmada e não fez check-in fica com falta,
     * e quem ainda estava na fila tem a reserva encerrada. A aula passa a REALIZADA.
     */
    public void fecharChamada(LocalDateTime agora) {
        if (estado == EstadoAula.CANCELADA) throw new RegraDeAulaViolada("Esta aula foi cancelada");
        if (estado == EstadoAula.REALIZADA) throw new RegraDeAulaViolada("A chamada desta aula já foi fechada");
        if (!iniciada(agora)) throw new RegraDeAulaViolada("A chamada só pode ser fechada depois que a aula começa");
        for (Reserva reserva : reservas) reserva.fecharChamada();
        estado = EstadoAula.REALIZADA;
    }

    public boolean podeFecharChamada(LocalDateTime agora) {
        return estado == EstadoAula.ABERTA && iniciada(agora);
    }

    public List<Reserva> comEstado(EstadoReserva situacao) {
        return reservas.stream().filter(r -> r.estado() == situacao).toList();
    }

    private Reserva reserva(Long reservaId) {
        return reservas.stream().filter(r -> r.id() != null && r.id().equals(reservaId)).findFirst()
                .orElseThrow(() -> new RegraDeAulaViolada("Reserva não encontrada nesta aula"));
    }

    /** Confere se a aula ainda aceita reservas neste momento. */
    public void validarReservasAbertas(LocalDateTime agora) {
        if (estado == EstadoAula.CANCELADA) throw new RegraDeAulaViolada("Esta aula foi cancelada");
        if (estado == EstadoAula.REALIZADA) throw new RegraDeAulaViolada("Esta aula já foi realizada");
        if (!temHorario()) {
            throw new RegraDeAulaViolada("Esta aula não tem data e horário definidos. Edite a aula antes de abrir reservas");
        }
        if (iniciada(agora)) throw new RegraDeAulaViolada("As reservas desta aula estão encerradas: ela já começou");
    }

    /**
     * Reserva para o aluno: com vaga, a reserva fica confirmada; sem vaga, o aluno entra no fim da fila de espera.
     * O mesmo aluno não pode ter duas reservas ativas na mesma aula.
     */
    public Reserva reservar(Long alunoId, String nomeAluno, LocalDateTime agora) {
        if (alunoId == null) throw new RegraDeAulaViolada("Selecione o aluno");
        validarReservasAbertas(agora);
        Optional<Reserva> existente = reservaAtivaDo(alunoId);
        if (existente.isPresent()) {
            throw new RegraDeAulaViolada(existente.get().estado() == EstadoReserva.FILA
                    ? Texto.limpo(nomeAluno) + " já está na fila de espera desta aula"
                    : Texto.limpo(nomeAluno) + " já tem vaga confirmada nesta aula");
        }
        EstadoReserva situacao = vagasLivres() > 0 ? EstadoReserva.CONFIRMADA : EstadoReserva.FILA;
        Reserva reserva = Reserva.nova(alunoId, Texto.limpo(nomeAluno), situacao, agora);
        reservas.add(reserva);
        return reserva;
    }

    /**
     * Cancela a reserva, se a política de cancelamento permitir (padrão Strategy).
     * A vaga liberada vai para o primeiro aluno da fila, que é devolvido.
     */
    public Optional<Reserva> cancelarReserva(Long reservaId, LocalDateTime agora, PoliticaDeCancelamento politica) {
        Reserva reserva = reserva(reservaId);
        if (reserva.estado() == EstadoReserva.CANCELADA) throw new RegraDeAulaViolada("Esta reserva já está cancelada");
        if (estado == EstadoAula.CANCELADA) throw new RegraDeAulaViolada("Esta aula foi cancelada");
        if (reserva.ativa()) politica.validar(this, reserva, agora);
        boolean liberouVaga = reserva.estado() == EstadoReserva.CONFIRMADA;
        reserva.cancelar("Cancelada pelo aluno");
        if (!liberouVaga) return Optional.empty();
        List<Reserva> promovidas = promoverFila();
        return promovidas.isEmpty() ? Optional.empty() : Optional.of(promovidas.get(0));
    }

    /** Ocupa as vagas livres com a fila, por ordem de chegada. */
    private List<Reserva> promoverFila() {
        List<Reserva> promovidas = new ArrayList<>();
        for (Reserva proxima : fila()) {
            if (vagasLivres() <= 0) break;
            proxima.confirmar();
            promovidas.add(proxima);
        }
        return promovidas;
    }

    public boolean temHorario() {
        return data != null && periodo != null;
    }

    public LocalDateTime inicio() {
        return LocalDateTime.of(data, periodo.inicio());
    }

    public LocalDateTime fim() {
        return LocalDateTime.of(data, periodo.fim());
    }

    public boolean iniciada(LocalDateTime agora) {
        return temHorario() && !agora.isBefore(inicio());
    }

    public boolean encerrada(LocalDateTime agora) {
        return temHorario() && !agora.isBefore(fim());
    }

    /** Aula que ainda ocupa a agenda (não cancelada e com horário). */
    public boolean ocupaAgenda() {
        return estado != EstadoAula.CANCELADA && temHorario();
    }

    public boolean sobrepoe(Aula outra) {
        return ocupaAgenda() && outra.ocupaAgenda() && data.equals(outra.data) && periodo.sobrepoe(outra.periodo);
    }

    public boolean mesmaAula(Aula outra) {
        return this == outra || (id != null && id.equals(outra.id));
    }

    /** Datas das aulas em que o aluno ficou com falta. */
    public List<java.time.LocalDate> faltasDo(Long alunoId) {
        return reservas.stream().filter(r -> r.estado() == EstadoReserva.FALTA && alunoId.equals(r.alunoId()))
                .map(r -> data).toList();
    }

    public Optional<Reserva> reservaAtivaDo(Long alunoId) {
        return reservas.stream().filter(r -> r.ativa() && alunoId.equals(r.alunoId())).findFirst();
    }

    /** Reservas que ocupam vaga: confirmadas, presentes e faltas. */
    public List<Reserva> confirmadas() {
        return reservas.stream().filter(r -> r.estado().ocupaVaga()).toList();
    }

    /** Fila de espera em ordem de chegada. */
    public List<Reserva> fila() {
        return reservas.stream().filter(r -> r.estado() == EstadoReserva.FILA)
                .sorted(Comparator.comparing(Reserva::criadaEm, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .thenComparing(Reserva::id, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public int posicaoNaFila(Reserva reserva) {
        return fila().indexOf(reserva) + 1;
    }

    public int vagasLivres() {
        return Math.max(0, capacidade - confirmadas().size());
    }

    /** Ex.: "Funcional (12/11/2026, 19:00–20:00)". Usado nas mensagens de choque de horário. */
    public String descricao() {
        return temHorario() ? nome + " (" + DATA.format(data) + ", " + periodo + ")" : nome;
    }

    public static Aula reconstituir(Long id, String nome, Long modalidadeId, Long salaId, Long instrutorId,
            LocalDate data, PeriodoAula periodo, int capacidade, EstadoAula estado, List<Reserva> reservas) {
        Aula aula = new Aula(id);
        aula.nome = nome;
        aula.modalidadeId = modalidadeId;
        aula.salaId = salaId;
        aula.instrutorId = instrutorId;
        aula.data = data;
        aula.periodo = periodo;
        aula.capacidade = capacidade;
        aula.estado = estado;
        aula.reservas.addAll(reservas);
        return aula;
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public Long modalidadeId() { return modalidadeId; }
    public Long salaId() { return salaId; }
    public Long instrutorId() { return instrutorId; }
    public LocalDate data() { return data; }
    public PeriodoAula periodo() { return periodo; }
    public int capacidade() { return capacidade; }
    public EstadoAula estado() { return estado; }
    public List<Reserva> reservas() { return List.copyOf(reservas); }
}
