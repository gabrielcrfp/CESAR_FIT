package br.cesarfit.treino.infrastructure.persistencia;

import jakarta.persistence.*;

/** Tabela `instrutor`: professores que prescrevem fichas. */
@Entity
@Table(name = "instrutor")
public class InstrutorJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 120)
    String nome;

    @Column(length = 12)
    String cref;

    @Column(length = 120)
    String especialidade;

    @Column(length = 30)
    String telefone;

    @Column(nullable = false)
    boolean ativo;

    protected InstrutorJpa() {}

    public Long getId() { return id; }
}
