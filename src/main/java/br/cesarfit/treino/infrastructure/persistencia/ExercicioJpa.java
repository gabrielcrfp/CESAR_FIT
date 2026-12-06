package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.GrupoMuscular;
import jakarta.persistence.*;

/** Tabela `exercicio`: catálogo de exercícios da academia. */
@Entity
@Table(name = "exercicio")
public class ExercicioJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 120)
    String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "grupo_muscular", length = 30)
    GrupoMuscular grupoMuscular;

    /** Equipamento do contexto de Manutenção, referenciado só pelo id. */
    @Column(name = "equipamento_id")
    Long equipamentoId;

    @Column(length = 1000)
    String detalhes;

    protected ExercicioJpa() {}

    public Long getId() { return id; }
}
