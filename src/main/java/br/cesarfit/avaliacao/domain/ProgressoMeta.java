package br.cesarfit.avaliacao.domain;

import java.time.LocalDateTime;

/** Entidade do histórico de progresso. A avaliação é referenciada por ID. */
public class ProgressoMeta {
    private Long id;
    private final Long avaliacaoId;
    private final Progresso progresso;
    private final LocalDateTime registradoEm;

    public ProgressoMeta(Long id, Long avaliacaoId, Progresso progresso, LocalDateTime registradoEm) {
        this.id = id;
        this.avaliacaoId = avaliacaoId;
        this.progresso = progresso;
        this.registradoEm = registradoEm;
    }

    /** Chamado pelo repositório ao gravar. */
    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Long avaliacaoId() { return avaliacaoId; }
    public Progresso progresso() { return progresso; }
    public LocalDateTime registradoEm() { return registradoEm; }
}
