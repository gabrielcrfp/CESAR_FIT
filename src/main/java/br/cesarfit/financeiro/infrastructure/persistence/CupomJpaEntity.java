package br.cesarfit.financeiro.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "fin_cupom")
public class CupomJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 20)
    public String codigo;
    @Column(nullable = false)
    public int percentual;
    @Column(nullable = false)
    public LocalDate validade;
    @Column(name = "limite_usos", nullable = false)
    public int limiteDeUsos;
    @Column(nullable = false)
    public int usos;
    @Column(nullable = false)
    public boolean ativo;
}
