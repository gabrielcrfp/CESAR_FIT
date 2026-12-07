package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.Divisao;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Tabela `execucao_treino`: cada treino registrado pelo aluno; os exercícios ficam em `carga_realizada`. */
@Entity
@Table(name = "execucao_treino", indexes = @Index(columnList = "aluno_id"))
public class ExecucaoDeTreinoJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    /** Aluno do contexto de Matrículas, referenciado só pelo id. */
    @Column(name = "aluno_id", nullable = false)
    Long alunoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ficha_id")
    FichaJpa ficha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    Divisao divisao;

    @Column(nullable = false)
    LocalDate data;

    @Column(name = "registrada_em", nullable = false)
    LocalDateTime registradaEm;

    @Column(length = 200)
    String observacao;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "carga_realizada", joinColumns = @JoinColumn(name = "execucao_id"))
    @OrderColumn(name = "ordem")
    List<CargaRealizadaJpa> cargas = new ArrayList<>();

    protected ExecucaoDeTreinoJpa() {}
}
