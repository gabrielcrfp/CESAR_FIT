package br.cesarfit.acesso.infrastructure;

import br.cesarfit.acesso.Perfil;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Tabela `conta_acesso`: uma conta por aluno ou professor, com a senha cifrada. */
@Entity
@Table(name = "conta_acesso", uniqueConstraints = @UniqueConstraint(columnNames = {"perfil", "pessoa_id"}))
public class ContaDeAcessoJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    Perfil perfil;

    /** Id do aluno (Matrículas) ou do instrutor (Treino). */
    @Column(name = "pessoa_id", nullable = false)
    Long pessoaId;

    @Column(name = "senha_cifrada", nullable = false, length = 200)
    String senhaCifrada;

    @Column(name = "criada_em", nullable = false)
    LocalDateTime criadaEm;

    @Column(name = "senha_alterada_em", nullable = false)
    LocalDateTime senhaAlteradaEm;

    protected ContaDeAcessoJpa() {}
}
