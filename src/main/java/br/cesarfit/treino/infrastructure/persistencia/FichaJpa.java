package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.Duracao;
import br.cesarfit.treino.domain.EstadoFicha;
import br.cesarfit.treino.domain.Objetivo;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tabela `ficha`: raiz do agregado; os itens ficam em `item_prescrito`. */
@Entity
@Table(name = "ficha", indexes = @Index(name = "idx_ficha_aluno", columnList = "aluno_id"))
public class FichaJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    /** Aluno do contexto de Matrículas, referenciado só pelo id. */
    @Column(name = "aluno_id", nullable = false)
    Long alunoId;

    @Column(nullable = false, length = 120)
    String titulo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrutor_id")
    InstrutorJpa instrutor;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    Objetivo objetivo;

    @Column(length = 1000)
    String observacoes;

    LocalDate inicio;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    Duracao duracao;

    LocalDate validade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    EstadoFicha estado;

    @OneToMany(mappedBy = "ficha", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderColumn(name = "ordem")
    List<ItemPrescritoJpa> itens = new ArrayList<>();

    protected FichaJpa() {}

    public Long getId() { return id; }
}
