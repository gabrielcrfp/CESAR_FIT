package br.cesarfit.treino.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Registro de um treino feito pelo aluno: qual divisão da ficha vigente, em que dia, quais exercícios
 * e com que carga. É o que alimenta o histórico, a evolução de carga e a sugestão do próximo treino.
 */
public class ExecucaoDeTreino {
    public static final int MAXIMO_OBSERVACAO = 200;

    private Long id;
    private final Long alunoId;
    private final Long fichaId;
    private final Divisao divisao;
    private final LocalDate data;
    private final LocalDateTime registradaEm;
    private final List<CargaRealizada> cargas;
    private final String observacao;

    private ExecucaoDeTreino(Long id, Long alunoId, Long fichaId, Divisao divisao, LocalDate data,
            LocalDateTime registradaEm, List<CargaRealizada> cargas, String observacao) {
        this.id = id;
        this.alunoId = alunoId;
        this.fichaId = fichaId;
        this.divisao = divisao;
        this.data = data;
        this.registradaEm = registradaEm;
        this.cargas = List.copyOf(cargas);
        this.observacao = observacao;
    }

    /**
     * Regras: a ficha precisa ser a vigente do aluno e não estar vencida; a divisão precisa existir nela;
     * os exercícios feitos precisam ser dessa divisão, sem repetir, e ao menos um; a mesma divisão
     * não é registrada duas vezes no mesmo dia.
     */
    public static ExecucaoDeTreino registrar(Ficha ficha, Long alunoId, String divisaoInformada,
            List<CargaRealizada> feitos, String observacao, List<ExecucaoDeTreino> registrosDoDia, LocalDateTime agora) {
        LocalDate hoje = agora.toLocalDate();
        if (ficha == null || !Objects.equals(ficha.alunoId(), alunoId) || !ficha.vigente()) {
            throw new RegraDeTreinoViolada("Você não tem uma ficha vigente. Procure um professor");
        }
        if (ficha.vencidaEm(hoje)) throw new RegraDeTreinoViolada("Sua ficha está vencida. Peça ao professor para renová-la");
        Divisao divisao = Divisao.de(divisaoInformada);
        Set<Long> daDivisao = new HashSet<>();
        for (ItemPrescrito item : ficha.itens()) if (item.divisao() == divisao) daDivisao.add(item.exercicioId());
        if (daDivisao.isEmpty()) throw new RegraDeTreinoViolada("O treino " + divisao + " não existe na sua ficha");
        if (feitos == null || feitos.isEmpty()) throw new RegraDeTreinoViolada("Marque pelo menos um exercício feito");
        Set<Long> vistos = new HashSet<>();
        for (CargaRealizada feito : feitos) {
            if (!daDivisao.contains(feito.exercicioId())) {
                throw new RegraDeTreinoViolada("Há exercício que não faz parte do treino " + divisao);
            }
            if (!vistos.add(feito.exercicioId())) throw new RegraDeTreinoViolada("Exercício repetido no registro");
        }
        boolean jaFeito = registrosDoDia.stream()
                .anyMatch(r -> r.data.equals(hoje) && r.divisao == divisao && Objects.equals(r.alunoId, alunoId));
        if (jaFeito) throw new RegraDeTreinoViolada("O treino " + divisao + " já foi registrado hoje");
        String obs = Texto.vazio(observacao) ? null : Texto.limpo(observacao);
        if (obs != null && obs.length() > MAXIMO_OBSERVACAO) {
            throw new RegraDeTreinoViolada("A observação pode ter no máximo " + MAXIMO_OBSERVACAO + " caracteres");
        }
        return new ExecucaoDeTreino(null, alunoId, ficha.id(), divisao, hoje, agora, feitos, obs);
    }

    public static ExecucaoDeTreino reconstituir(Long id, Long alunoId, Long fichaId, Divisao divisao, LocalDate data,
            LocalDateTime registradaEm, List<CargaRealizada> cargas, String observacao) {
        return new ExecucaoDeTreino(id, alunoId, fichaId, divisao, data, registradaEm, cargas, observacao);
    }

    /** O aluno pode desfazer um registro feito por engano, mas só no mesmo dia. */
    public void garantirQuePodeSerDesfeita(Long alunoSolicitante, LocalDate hoje) {
        if (!Objects.equals(alunoId, alunoSolicitante)) throw new RegraDeTreinoViolada("Registro de treino não encontrado");
        if (!data.equals(hoje)) throw new RegraDeTreinoViolada("Só é possível desfazer o registro no mesmo dia");
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Long alunoId() { return alunoId; }
    public Long fichaId() { return fichaId; }
    public Divisao divisao() { return divisao; }
    public LocalDate data() { return data; }
    public LocalDateTime registradaEm() { return registradaEm; }
    public List<CargaRealizada> cargas() { return cargas; }
    public String observacao() { return observacao; }
}
