package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.Divisao;
import jakarta.persistence.*;

/** Tabela `item_prescrito`: um exercício dentro da ficha, com os parâmetros de execução. */
@Entity
@Table(name = "item_prescrito")
public class ItemPrescritoJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ficha_id", nullable = false)
    FichaJpa ficha;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercicio_id", nullable = false)
    ExercicioJpa exercicio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    Divisao divisao;

    int series;

    @Column(length = 10)
    String repeticoes;

    @Column(name = "descanso_segundos")
    int descansoSegundos;

    Double carga;

    /** Só nos exercícios de Cardio, prescritos por tempo. */
    @Column(name = "duracao_minutos")
    Integer duracaoMinutos;

    @Column(length = 200)
    String observacao;

    protected ItemPrescritoJpa() {}

    ItemPrescritoJpa(FichaJpa ficha, ExercicioJpa exercicio) {
        this.ficha = ficha;
        this.exercicio = exercicio;
    }
}
