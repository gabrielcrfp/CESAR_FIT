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

@Entity
@Table(name = "fin_despesa_recorrente")
public class DespesaRecorrenteJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, length = 120)
    public String descricao;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public CategoriaDespesa categoria;
    @Column(length = 120)
    public String fornecedor;
    @Column(precision = 10, scale = 2)
    public BigDecimal valor;
    @Column(name = "valor_variavel", nullable = false)
    public boolean valorVariavel;
    @Column(nullable = false)
    public int dia;
    @Column(nullable = false, length = 7)
    public String inicio;
    public Integer meses;
    @Column(nullable = false)
    public boolean ativa;
}
