package br.cesarfit.treino.domain;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Pedido de ficha montado pelo próprio aluno: ele escolhe os exercícios e as divisões e envia para um
 * professor. O professor aprova (criando a ficha, com séries, repetições e vigência definidas por ele)
 * ou recusa explicando o motivo. Enquanto está pendente, o aluno pode cancelar.
 */
public class SolicitacaoDeFicha {
    public static final int MAXIMO_MENSAGEM = 300;
    public static final int MAXIMO_POR_DIVISAO = 10;

    private Long id;
    private final Long alunoId;
    private final Long instrutorId;
    private final Objetivo objetivo;
    private final List<ExercicioSolicitado> exercicios;
    private final String mensagem;
    private final LocalDateTime criadaEm;
    private EstadoSolicitacao estado;
    private LocalDateTime respondidaEm;
    private String resposta;
    private Long fichaId;

    private SolicitacaoDeFicha(Long id, Long alunoId, Long instrutorId, Objetivo objetivo,
            List<ExercicioSolicitado> exercicios, String mensagem, LocalDateTime criadaEm, EstadoSolicitacao estado,
            LocalDateTime respondidaEm, String resposta, Long fichaId) {
        this.id = id;
        this.alunoId = alunoId;
        this.instrutorId = instrutorId;
        this.objetivo = objetivo;
        this.exercicios = List.copyOf(exercicios);
        this.mensagem = mensagem;
        this.criadaEm = criadaEm;
        this.estado = estado;
        this.respondidaEm = respondidaEm;
        this.resposta = resposta;
        this.fichaId = fichaId;
    }

    /**
     * Regras: aluno ativo; professor escolhido e ativo; objetivo informado; ao menos um exercício, sem repetir,
     * no máximo 10 por divisão; mensagem de até 300 caracteres; só uma solicitação pendente por aluno.
     */
    public static SolicitacaoDeFicha solicitar(Long alunoId, boolean alunoAtivo, Instrutor instrutor, String objetivo,
            List<ExercicioSolicitado> exercicios, String mensagem, List<SolicitacaoDeFicha> doAluno, LocalDateTime agora) {
        if (!alunoAtivo) throw new RegraDeTreinoViolada("Sua matrícula está inativa. Procure a recepção");
        if (instrutor == null) throw new RegraDeTreinoViolada("Escolha o professor que vai analisar o pedido");
        if (!instrutor.ativo()) throw new RegraDeTreinoViolada("Este professor não está recebendo pedidos no momento");
        Objetivo escolhido = Objetivo.de(objetivo)
                .orElseThrow(() -> new RegraDeTreinoViolada("Escolha o objetivo do treino"));
        if (exercicios == null || exercicios.isEmpty()) throw new RegraDeTreinoViolada("Escolha pelo menos um exercício");
        Set<Long> vistos = new HashSet<>();
        Map<Divisao, Integer> porDivisao = new EnumMap<>(Divisao.class);
        for (ExercicioSolicitado e : exercicios) {
            if (!vistos.add(e.exercicioId())) throw new RegraDeTreinoViolada("Há exercício repetido no pedido");
            if (porDivisao.merge(e.divisao(), 1, Integer::sum) > MAXIMO_POR_DIVISAO) {
                throw new RegraDeTreinoViolada("O treino " + e.divisao() + " pode ter no máximo " + MAXIMO_POR_DIVISAO + " exercícios");
            }
        }
        String texto = Texto.vazio(mensagem) ? null : Texto.limpo(mensagem);
        if (texto != null && texto.length() > MAXIMO_MENSAGEM) {
            throw new RegraDeTreinoViolada("A mensagem pode ter no máximo " + MAXIMO_MENSAGEM + " caracteres");
        }
        if (doAluno.stream().anyMatch(s -> s.estado == EstadoSolicitacao.PENDENTE)) {
            throw new RegraDeTreinoViolada("Você já tem um pedido aguardando o professor. Cancele-o para enviar outro");
        }
        return new SolicitacaoDeFicha(null, alunoId, instrutor.id(), escolhido, exercicios, texto, agora,
                EstadoSolicitacao.PENDENTE, null, null, null);
    }

    public static SolicitacaoDeFicha reconstituir(Long id, Long alunoId, Long instrutorId, Objetivo objetivo,
            List<ExercicioSolicitado> exercicios, String mensagem, LocalDateTime criadaEm, EstadoSolicitacao estado,
            LocalDateTime respondidaEm, String resposta, Long fichaId) {
        return new SolicitacaoDeFicha(id, alunoId, instrutorId, objetivo, exercicios, mensagem, criadaEm, estado,
                respondidaEm, resposta, fichaId);
    }

    public void garantirPendente() {
        if (estado != EstadoSolicitacao.PENDENTE) throw new RegraDeTreinoViolada("Este pedido já foi respondido ou cancelado");
    }

    /** Aprovada quando o professor cria a ficha a partir do pedido. */
    public void aprovar(Ficha ficha, LocalDateTime agora) {
        garantirPendente();
        if (ficha == null || !Objects.equals(ficha.alunoId(), alunoId)) {
            throw new RegraDeTreinoViolada("A ficha precisa ser do aluno que fez o pedido");
        }
        estado = EstadoSolicitacao.APROVADA;
        fichaId = ficha.id();
        respondidaEm = agora;
    }

    /** O professor recusa explicando o motivo; outro professor não pode responder por ele (a gestão pode). */
    public void recusar(Long professorQueResponde, String motivo, LocalDateTime agora) {
        garantirPendente();
        if (professorQueResponde != null && !Objects.equals(professorQueResponde, instrutorId)) {
            throw new RegraDeTreinoViolada("Este pedido foi enviado para outro professor");
        }
        if (Texto.vazio(motivo)) throw new RegraDeTreinoViolada("Explique ao aluno o motivo da recusa");
        String texto = Texto.limpo(motivo);
        if (texto.length() > MAXIMO_MENSAGEM) {
            throw new RegraDeTreinoViolada("O motivo pode ter no máximo " + MAXIMO_MENSAGEM + " caracteres");
        }
        estado = EstadoSolicitacao.RECUSADA;
        resposta = texto;
        respondidaEm = agora;
    }

    public void cancelar(Long alunoSolicitante, LocalDateTime agora) {
        if (!Objects.equals(alunoId, alunoSolicitante)) throw new RegraDeTreinoViolada("Pedido não encontrado");
        garantirPendente();
        estado = EstadoSolicitacao.CANCELADA;
        respondidaEm = agora;
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Long alunoId() { return alunoId; }
    public Long instrutorId() { return instrutorId; }
    public Objetivo objetivo() { return objetivo; }
    public List<ExercicioSolicitado> exercicios() { return exercicios; }
    public String mensagem() { return mensagem; }
    public LocalDateTime criadaEm() { return criadaEm; }
    public EstadoSolicitacao estado() { return estado; }
    public LocalDateTime respondidaEm() { return respondidaEm; }
    public String resposta() { return resposta; }
    public Long fichaId() { return fichaId; }
}
