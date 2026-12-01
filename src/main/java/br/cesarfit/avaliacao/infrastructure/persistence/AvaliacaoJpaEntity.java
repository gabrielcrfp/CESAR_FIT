package br.cesarfit.avaliacao.infrastructure.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "avaliacao", indexes = @Index(name = "idx_avaliacao_aluno_medida", columnList = "aluno_id, medida"))
public class AvaliacaoJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(name = "aluno_id", nullable = false)
    Long alunoId;
    @Embedded
    MedidaEmbeddable medida;
    @Column(nullable = false)
    double valor;
    @Column(name = "registrada_em", nullable = false)
    LocalDate registradaEm;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "avaliacao_id", nullable = false)
    @OrderBy("id")
    List<FeedbackJpaEntity> feedbacks = new ArrayList<>();
}
