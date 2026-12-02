package br.cesarfit.financeiro.infrastructure.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fin_mensalidade", uniqueConstraints = @UniqueConstraint(columnNames = {"matricula_id", "competencia"}))
public class MensalidadeJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "aluno_id", nullable = false)
    public Long alunoId;
    @Column(name = "matricula_id", nullable = false)
    public Long matriculaId;
    @Column(nullable = false, length = 7)
    public String competencia;
    @Column(name = "valor_original", nullable = false, precision = 10, scale = 2)
    public BigDecimal valorOriginal;
    @Column(nullable = false)
    public LocalDate vencimento;
    @Column(length = 20)
    public String cupom;
    @Column(precision = 10, scale = 2)
    public BigDecimal desconto;
    @Column(name = "principal_aberto", nullable = false, precision = 10, scale = 2)
    public BigDecimal principalAberto;
    @Column(name = "encargos_pendentes", precision = 10, scale = 2)
    public BigDecimal encargosPendentes;
    @Column(name = "multa_cobrada", precision = 10, scale = 2)
    public BigDecimal multaCobrada;
    @Column(name = "juros_cobrados", precision = 10, scale = 2)
    public BigDecimal jurosCobrados;
    @Column(name = "juros_calculados_ate")
    public LocalDate jurosCalculadosAte;
    @Column(name = "quitada_em")
    public LocalDate quitadaEm;
    @Column(length = 120)
    public String plano;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "fin_pagamento_mensalidade", joinColumns = @JoinColumn(name = "mensalidade_id"))
    @OrderColumn(name = "ordem")
    public List<PagamentoMensalidadeEmbeddable> pagamentos = new ArrayList<>();
}
