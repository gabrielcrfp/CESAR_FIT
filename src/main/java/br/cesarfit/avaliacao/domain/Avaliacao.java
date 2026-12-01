package br.cesarfit.avaliacao.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Raiz do agregado Avaliação: registro pontual de uma medida do aluno em certa data. */
public class Avaliacao {
    private Long id;
    private final Long alunoId;
    private final Medida medida;
    private Valor valor;
    private final LocalDate registradaEm;
    private final List<Feedback> feedbacks;

    private Avaliacao(Long id, Long alunoId, Medida medida, Valor valor, LocalDate registradaEm,
            List<Feedback> feedbacks) {
        this.id = id;
        this.alunoId = alunoId;
        this.medida = medida;
        this.valor = valor;
        this.registradaEm = registradaEm;
        this.feedbacks = new ArrayList<>(feedbacks);
    }

    public static Avaliacao registrar(Long alunoId, Medida medida, Valor valor, LocalDate registradaEm) {
        if (alunoId == null) throw new ErroDeNegocio("Aluno é obrigatório");
        if (medida == null) throw new ErroDeNegocio("Medida é obrigatória");
        if (valor == null) throw new ErroDeNegocio("Dados inválidos");
        if (registradaEm == null) throw new ErroDeNegocio("Data da avaliação é obrigatória");
        if (registradaEm.isAfter(LocalDate.now())) {
            throw new ErroDeNegocio("A data da avaliação não pode estar no futuro");
        }
        return new Avaliacao(null, alunoId, medida, valor, registradaEm, List.of());
    }

    /** Reconstrói uma avaliação já gravada. */
    public static Avaliacao reconstituir(Long id, Long alunoId, Medida medida, Valor valor,
            LocalDate registradaEm, List<Feedback> feedbacks) {
        return new Avaliacao(id, alunoId, medida, valor, registradaEm, feedbacks);
    }

    /** Alterar o valor é bloqueado quando a avaliação já foi usada por meta ou progresso. */
    public void alterarValor(Valor novo, boolean vinculadaAMeta) {
        if (vinculadaAMeta) throw new ErroDeNegocio("Avaliação vinculada a meta não pode ser alterada");
        this.valor = novo;
    }

    public Feedback adicionarFeedback(String texto) {
        Feedback feedback = new Feedback(texto);
        feedbacks.add(feedback);
        return feedback;
    }

    /** Chamado pelo repositório ao gravar. */
    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Long alunoId() { return alunoId; }
    public Medida medida() { return medida; }
    public Valor valor() { return valor; }
    public LocalDate registradaEm() { return registradaEm; }
    public List<Feedback> feedbacks() { return List.copyOf(feedbacks); }
}
