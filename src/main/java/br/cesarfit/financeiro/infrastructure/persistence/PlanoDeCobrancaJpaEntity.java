package br.cesarfit.financeiro.infrastructure.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.FetchType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fin_plano_cobranca")
public class PlanoDeCobrancaJpaEntity {
    @Id
    @Column(name = "matricula_id")
    public Long matriculaId;
    @Column(name = "plano_id", nullable = false)
    public Long planoId;
    @Column(name = "alterado_em")
    public LocalDate alteradoEm;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "fin_troca_plano", joinColumns = @JoinColumn(name = "matricula_id"))
    @OrderColumn(name = "ordem")
    public List<TrocaDePlanoEmbeddable> trocas = new ArrayList<>();
}
