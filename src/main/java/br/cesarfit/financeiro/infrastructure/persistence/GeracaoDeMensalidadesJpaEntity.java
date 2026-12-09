package br.cesarfit.financeiro.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Registro de cada vez que as próximas mensalidades foram geradas (rotina diária ou botão "Gerar agora"). */
@Entity
@Table(name = "fin_geracao_mensalidades")
public class GeracaoDeMensalidadesJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public LocalDateTime quando;
    @Column(nullable = false)
    public boolean manual;
    @Column(nullable = false)
    public int geradas;
    @Column(length = 300)
    public String erro;
}
