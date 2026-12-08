package br.cesarfit.acesso.infrastructure;

import br.cesarfit.acesso.Perfil;
import br.cesarfit.acesso.domain.PedidoDeRedefinicao;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Tabela `pedido_redefinicao_senha`: pedidos de "esqueci minha senha" aguardando ou respondidos pela gestão. */
@Entity
@Table(name = "pedido_redefinicao_senha")
public class PedidoDeRedefinicaoJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    Perfil perfil;

    /** Id do aluno (Matrículas) ou do instrutor (Treino). */
    @Column(name = "pessoa_id", nullable = false)
    Long pessoaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    PedidoDeRedefinicao.Estado estado;

    @Column(name = "pedido_em", nullable = false)
    LocalDateTime pedidoEm;

    @Column(name = "respondido_em")
    LocalDateTime respondidoEm;

    protected PedidoDeRedefinicaoJpa() {}
}
