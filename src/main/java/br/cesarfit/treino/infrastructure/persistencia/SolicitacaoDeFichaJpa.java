package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.EstadoSolicitacao;
import br.cesarfit.treino.domain.Objetivo;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Tabela `solicitacao_ficha`: pedidos de ficha dos alunos; os exercícios ficam em `exercicio_solicitado`. */
@Entity
@Table(name = "solicitacao_ficha", indexes = @Index(columnList = "aluno_id"))
public class SolicitacaoDeFichaJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    /** Aluno do contexto de Matrículas, referenciado só pelo id. */
    @Column(name = "aluno_id", nullable = false)
    Long alunoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instrutor_id")
    InstrutorJpa instrutor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    Objetivo objetivo;

    @Column(length = 300)
    String mensagem;

    @Column(name = "criada_em", nullable = false)
    LocalDateTime criadaEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    EstadoSolicitacao estado;

    @Column(name = "respondida_em")
    LocalDateTime respondidaEm;

    @Column(length = 300)
    String resposta;

    /** Ficha criada na aprovação (só o id: a ficha pode ser excluída depois de substituída). */
    @Column(name = "ficha_id")
    Long fichaId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "exercicio_solicitado", joinColumns = @JoinColumn(name = "solicitacao_id"))
    @OrderColumn(name = "ordem")
    List<ExercicioSolicitadoJpa> exercicios = new ArrayList<>();

    protected SolicitacaoDeFichaJpa() {}
}
