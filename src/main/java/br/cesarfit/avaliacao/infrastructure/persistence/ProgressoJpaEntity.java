package br.cesarfit.avaliacao.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "progresso_meta")
public class ProgressoJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(name = "avaliacao_id", nullable = false)
    Long avaliacaoId;
    @Embedded
    ProgressoEmbeddable progresso;
    @Column(name = "registrado_em", nullable = false)
    LocalDateTime registradoEm;
}
