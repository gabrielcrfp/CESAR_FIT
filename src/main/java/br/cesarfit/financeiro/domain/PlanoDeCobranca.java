package br.cesarfit.financeiro.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Plano que o financeiro cobra de uma matrícula a partir da próxima fatura, com o histórico das trocas.
 * As mensalidades já geradas não mudam; a matrícula em si (outro contexto) também não.
 */
public class PlanoDeCobranca {
    private final Long matriculaId;
    private Long planoId;
    private LocalDate alteradoEm;
    private final List<TrocaDePlano> trocas = new ArrayList<>();

    public PlanoDeCobranca(Long matriculaId, Long planoId, LocalDate alteradoEm, List<TrocaDePlano> trocas) {
        if (matriculaId == null) throw new ErroFinanceiro("Informe a matrícula");
        if (planoId == null) throw new ErroFinanceiro("Selecione o plano");
        this.matriculaId = matriculaId;
        this.planoId = planoId;
        this.alteradoEm = alteradoEm;
        if (trocas != null) this.trocas.addAll(trocas);
    }

    /** Começa a partir do plano da matrícula, ainda sem trocas. */
    public static PlanoDeCobranca doPlanoDaMatricula(Long matriculaId, Long planoDaMatricula) {
        return new PlanoDeCobranca(matriculaId, planoDaMatricula, null, List.of());
    }

    public void trocarPara(Long novoPlanoId, LocalDate hoje) {
        if (novoPlanoId == null) throw new ErroFinanceiro("Selecione o plano");
        if (Objects.equals(novoPlanoId, planoId)) throw new ErroFinanceiro("O aluno já é cobrado neste plano");
        trocas.add(new TrocaDePlano(hoje, planoId, novoPlanoId));
        this.planoId = novoPlanoId;
        this.alteradoEm = hoje;
    }

    public Long matriculaId() { return matriculaId; }
    public Long planoId() { return planoId; }
    public LocalDate alteradoEm() { return alteradoEm; }
    public List<TrocaDePlano> trocas() { return Collections.unmodifiableList(trocas); }
}
