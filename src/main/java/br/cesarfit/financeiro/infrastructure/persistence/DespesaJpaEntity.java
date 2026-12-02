package br.cesarfit.financeiro.infrastructure.persistence;

import br.cesarfit.financeiro.domain.CategoriaDespesa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fin_despesa")
public class DespesaJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, length = 120)
    public String descricao;
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal valor;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public CategoriaDespesa categoria;
    @Column(nullable = false)
    public LocalDate data;
    @Column(length = 120)
    public String fornecedor;
    @Column(name = "recorrencia_id")
    public Long recorrenciaId;
}
