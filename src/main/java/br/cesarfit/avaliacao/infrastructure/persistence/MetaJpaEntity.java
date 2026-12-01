package br.cesarfit.avaliacao.infrastructure.persistence;

import br.cesarfit.avaliacao.domain.EstadoMeta;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "meta_avaliacao",
        indexes = @Index(name = "idx_meta_avaliacao_aluno_medida", columnList = "aluno_id, medida"))
public class MetaJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Version
    long versao;
    @Column(name = "aluno_id", nullable = false)
    Long alunoId;
    @Embedded
    MedidaEmbeddable medida;
    @Column(name = "valor_inicial", nullable = false)
    double valorInicial;
    @Column(name = "valor_alvo", nullable = false)
    double valorAlvo;
    @Column(name = "avaliacao_inicial_id", nullable = false)
    Long avaliacaoInicialId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    EstadoMeta estado;
    @Embedded
    ProgressoEmbeddable progresso;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "meta_id", nullable = false)
    @OrderBy("registradoEm, id")
    List<ProgressoJpaEntity> progressos = new ArrayList<>();
}
