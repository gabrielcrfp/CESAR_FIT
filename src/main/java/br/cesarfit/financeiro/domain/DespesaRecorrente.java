package br.cesarfit.financeiro.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * Raiz de agregado: despesa que se repete todo mês (sem prazo) ou por um número de meses (parcelas).
 * Regras: começa no mês da primeira despesa e vence no mesmo dia (último dia, em mês mais curto);
 * valor fixo é lançado sozinho; valor variável (água, luz) fica "a lançar" até alguém informar o valor;
 * parcelas param depois do último mês; pode ser encerrada, e aí para de repetir.
 */
public class DespesaRecorrente {
    private Long id;
    private final String descricao;
    private final CategoriaDespesa categoria;
    private final String fornecedor;
    private final Dinheiro valor;
    private final boolean valorVariavel;
    private final int dia;
    private final YearMonth inicio;
    private final Integer meses;
    private boolean ativa;

    public DespesaRecorrente(Long id, String descricao, CategoriaDespesa categoria, String fornecedor,
            Dinheiro valor, boolean valorVariavel, int dia, YearMonth inicio, Integer meses, boolean ativa) {
        this.id = id;
        this.descricao = descricao;
        this.categoria = categoria;
        this.fornecedor = fornecedor;
        this.valor = valor;
        this.valorVariavel = valorVariavel;
        this.dia = dia;
        this.inicio = inicio;
        this.meses = meses;
        this.ativa = ativa;
    }

    /** Cria a repetição a partir da primeira despesa, já validada. */
    public static DespesaRecorrente aPartirDe(Despesa primeira, Repeticao repeticao) {
        if (repeticao == null || !repeticao.repete()) throw new ErroFinanceiro("A despesa não se repete");
        return new DespesaRecorrente(null, primeira.descricao(), primeira.categoria(), primeira.fornecedor(),
                repeticao.valorVariavel() ? null : primeira.valor(), repeticao.valorVariavel(),
                primeira.data().getDayOfMonth(), YearMonth.from(primeira.data()), repeticao.meses(), true);
    }

    public int parcela(YearMonth competencia) {
        return (int) ChronoUnit.MONTHS.between(inicio.atDay(1), competencia.atDay(1)) + 1;
    }

    /** Se a repetição ainda vale naquele mês (ativa, já começou e, se tem prazo, não terminou). */
    public boolean valeEm(YearMonth competencia) {
        return ativa && !competencia.isBefore(inicio) && (meses == null || parcela(competencia) <= meses);
    }

    public LocalDate vencimentoEm(YearMonth competencia) {
        return competencia.atDay(Math.min(dia, competencia.lengthOfMonth()));
    }

    /** Data do lançamento: o dia da repetição, ou hoje se ele ainda não chegou (nunca data futura). */
    public LocalDate dataDoLancamento(YearMonth competencia, LocalDate hoje) {
        LocalDate vencimento = vencimentoEm(competencia);
        return vencimento.isAfter(hoje) ? hoje : vencimento;
    }

    public String descricaoDaRepeticao(YearMonth competencia) {
        return meses == null ? "Todo mês" : "Parcela " + parcela(competencia) + " de " + meses;
    }

    public void encerrar() {
        if (!ativa) throw new ErroFinanceiro("Esta repetição já está encerrada");
        ativa = false;
    }

    public void atribuirId(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String descricao() { return descricao; }
    public CategoriaDespesa categoria() { return categoria; }
    public String fornecedor() { return fornecedor; }
    public Dinheiro valor() { return valor; }
    public boolean valorVariavel() { return valorVariavel; }
    public int dia() { return dia; }
    public YearMonth inicio() { return inicio; }
    public Integer meses() { return meses; }
    public boolean ativa() { return ativa; }
}
