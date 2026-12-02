package br.cesarfit.financeiro.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Raiz de agregado: a mensalidade de uma matrícula em uma competência (mês).
 *
 * Regras da regularização:
 * - depois do vencimento, a multa é aplicada uma única vez sobre o principal em aberto;
 * - os juros correm por dia de atraso sobre o principal em aberto e são somados a cada atualização;
 * - o pagamento pode ser parcial ou integral; ele abate primeiro os encargos e depois o principal;
 * - não se paga mais que o saldo, nem com data anterior ao último pagamento;
 * - quando o saldo chega a zero, a mensalidade fica QUITADA e não aceita mais pagamentos;
 * - só mensalidade em aberto (no prazo e sem pagamento) pode ter o vencimento alterado.
 */
public class Mensalidade {
    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Long id;
    private final Long alunoId;
    private final Long matriculaId;
    private final YearMonth competencia;
    private final Dinheiro valorOriginal;
    private LocalDate vencimento;
    private String cupom;
    private Dinheiro desconto;
    private Dinheiro principalAberto;
    private Dinheiro encargosPendentes;
    private Dinheiro multaCobrada;
    private Dinheiro jurosCobrados;
    private LocalDate jurosCalculadosAte;
    private LocalDate quitadaEm;
    private final List<PagamentoMensalidade> pagamentos = new ArrayList<>();
    private final String plano;

    public Mensalidade(Long id, Long alunoId, Long matriculaId, YearMonth competencia, Dinheiro valorOriginal,
            LocalDate vencimento, String cupom, Dinheiro desconto, Dinheiro principalAberto,
            Dinheiro encargosPendentes, Dinheiro multaCobrada, Dinheiro jurosCobrados,
            LocalDate jurosCalculadosAte, LocalDate quitadaEm, List<PagamentoMensalidade> pagamentos, String plano) {
        this.plano = plano;
        this.id = id;
        this.alunoId = alunoId;
        this.matriculaId = matriculaId;
        this.competencia = competencia;
        this.valorOriginal = valorOriginal;
        this.vencimento = vencimento;
        this.cupom = cupom;
        this.desconto = desconto == null ? Dinheiro.ZERO : desconto;
        this.principalAberto = principalAberto;
        this.encargosPendentes = encargosPendentes == null ? Dinheiro.ZERO : encargosPendentes;
        this.multaCobrada = multaCobrada == null ? Dinheiro.ZERO : multaCobrada;
        this.jurosCobrados = jurosCobrados == null ? Dinheiro.ZERO : jurosCobrados;
        this.jurosCalculadosAte = jurosCalculadosAte;
        this.quitadaEm = quitadaEm;
        if (pagamentos != null) this.pagamentos.addAll(pagamentos);
    }

    /** Fábrica: gera a mensalidade do mês com o valor do plano. O vencimento deve cair dentro da competência. */
    public static Mensalidade gerar(Long alunoId, Long matriculaId, YearMonth competencia, Dinheiro valor,
            LocalDate vencimento) {
        return gerar(alunoId, matriculaId, competencia, valor, vencimento, null);
    }

    /** Gera guardando o nome do plano cobrado, para o histórico. */
    public static Mensalidade gerar(Long alunoId, Long matriculaId, YearMonth competencia, Dinheiro valor,
            LocalDate vencimento, String plano) {
        if (alunoId == null || matriculaId == null) throw new ErroFinanceiro("A mensalidade exige uma matrícula");
        if (competencia == null) throw new ErroFinanceiro("Informe a competência (mês de referência)");
        if (valor == null || !valor.positivo()) throw new ErroFinanceiro("O valor da mensalidade deve ser maior que zero");
        if (vencimento == null) throw new ErroFinanceiro("Informe a data de vencimento");
        if (!YearMonth.from(vencimento).equals(competencia)) {
            throw new ErroFinanceiro("O vencimento deve cair dentro da competência " + competencia.format(
                    DateTimeFormatter.ofPattern("MM/yyyy")));
        }
        return new Mensalidade(null, alunoId, matriculaId, competencia, valor, vencimento, null, Dinheiro.ZERO,
                valor, Dinheiro.ZERO, Dinheiro.ZERO, Dinheiro.ZERO, null, null, List.of(), plano);
    }

    /* ---------------- consulta ---------------- */

    public long diasDeAtraso(LocalDate data) {
        LocalDate fim = quitadaEm != null && quitadaEm.isBefore(data) ? quitadaEm : data;
        return fim.isAfter(vencimento) ? ChronoUnit.DAYS.between(vencimento, fim) : 0;
    }

    public boolean vencidaEm(LocalDate data) {
        return quitadaEm == null && data.isAfter(vencimento);
    }

    public SituacaoMensalidade situacao(LocalDate hoje) {
        if (quitadaEm != null) return SituacaoMensalidade.QUITADA;
        if (!pagamentos.isEmpty()) return SituacaoMensalidade.PARCIAL;
        return vencidaEm(hoje) ? SituacaoMensalidade.VENCIDA : SituacaoMensalidade.EM_ABERTO;
    }

    /** Quanto custa quitar na data informada, sem alterar a mensalidade (usada na tela e no pagamento). */
    public PrevisaoDeSaldo previsao(LocalDate data, PoliticaDeEncargos politica) {
        if (quitadaEm != null) {
            return new PrevisaoDeSaldo(diasDeAtraso(data), Dinheiro.ZERO, multaCobrada, jurosCobrados, Dinheiro.ZERO);
        }
        Dinheiro multaNova = Dinheiro.ZERO;
        Dinheiro jurosNovos = Dinheiro.ZERO;
        if (data.isAfter(vencimento)) {
            if (multaCobrada.zero() && principalAberto.positivo()) multaNova = politica.multa(principalAberto);
            LocalDate desde = jurosCalculadosAte == null ? vencimento : jurosCalculadosAte;
            jurosNovos = politica.juros(principalAberto, ChronoUnit.DAYS.between(desde, data));
        }
        Dinheiro total = principalAberto.mais(encargosPendentes).mais(multaNova).mais(jurosNovos);
        return new PrevisaoDeSaldo(diasDeAtraso(data), principalAberto, multaCobrada.mais(multaNova),
                jurosCobrados.mais(jurosNovos), total);
    }

    /* ---------------- regularização ---------------- */

    /** Lança no saldo a multa (uma vez) e os juros acumulados até a data. */
    void atualizarEncargos(LocalDate data, PoliticaDeEncargos politica) {
        if (quitadaEm != null || !data.isAfter(vencimento)) return;
        if (multaCobrada.zero() && principalAberto.positivo()) {
            Dinheiro multa = politica.multa(principalAberto);
            multaCobrada = multa;
            encargosPendentes = encargosPendentes.mais(multa);
        }
        LocalDate desde = jurosCalculadosAte == null ? vencimento : jurosCalculadosAte;
        long dias = ChronoUnit.DAYS.between(desde, data);
        if (dias > 0) {
            Dinheiro juros = politica.juros(principalAberto, dias);
            jurosCobrados = jurosCobrados.mais(juros);
            encargosPendentes = encargosPendentes.mais(juros);
            jurosCalculadosAte = data;
        }
    }

    public PagamentoMensalidade pagar(Dinheiro valor, LocalDate data, PoliticaDeEncargos politica) {
        if (quitadaEm != null) throw new ErroFinanceiro("Esta mensalidade já está quitada");
        if (valor == null || !valor.positivo()) throw new ErroFinanceiro("O valor pago deve ser maior que zero");
        if (data == null) throw new ErroFinanceiro("Informe a data do pagamento");
        if (!pagamentos.isEmpty() && data.isBefore(pagamentos.get(pagamentos.size() - 1).data())) {
            throw new ErroFinanceiro("A data do pagamento não pode ser anterior ao último pagamento ("
                    + pagamentos.get(pagamentos.size() - 1).data().format(BR) + ")");
        }
        atualizarEncargos(data, politica);
        Dinheiro saldo = principalAberto.mais(encargosPendentes);
        if (valor.maiorQue(saldo)) {
            throw new ErroFinanceiro("O valor pago (" + valor + ") é maior que o saldo devedor de " + saldo);
        }
        Dinheiro paraEncargos = valor.menor(encargosPendentes);
        Dinheiro paraPrincipal = valor.menos(paraEncargos);
        encargosPendentes = encargosPendentes.menos(paraEncargos);
        principalAberto = principalAberto.menos(paraPrincipal);
        Dinheiro saldoApos = principalAberto.mais(encargosPendentes);
        PagamentoMensalidade pagamento = new PagamentoMensalidade(data, valor, paraEncargos, paraPrincipal, saldoApos);
        pagamentos.add(pagamento);
        if (saldoApos.zero()) quitadaEm = data;
        return pagamento;
    }

    /**
     * Desconto do cupom sobre o principal. Só para mensalidade ainda no prazo, sem pagamentos
     * e sem outro cupom. A validade e o limite de usos são conferidos pelo próprio cupom.
     */
    public Dinheiro aplicarCupom(Cupom cupomUsado, LocalDate hoje) {
        if (quitadaEm != null) throw new ErroFinanceiro("Não é possível aplicar cupom em mensalidade quitada");
        if (cupom != null) throw new ErroFinanceiro("Esta mensalidade já usou o cupom " + cupom);
        if (!pagamentos.isEmpty()) throw new ErroFinanceiro("O cupom só pode ser aplicado antes do primeiro pagamento");
        if (vencidaEm(hoje)) throw new ErroFinanceiro("Cupom não vale para mensalidade vencida: regularize antes");
        cupomUsado.registrarUso(hoje);
        Dinheiro valorDesconto = principalAberto.percentual(java.math.BigDecimal.valueOf(cupomUsado.percentual()));
        desconto = valorDesconto;
        principalAberto = principalAberto.menos(valorDesconto);
        cupom = cupomUsado.codigo();
        return valorDesconto;
    }

    /**
     * Altera o vencimento de uma mensalidade ainda em aberto (no prazo, sem pagamento).
     * Vencida não pode, para não apagar multa e juros; o novo vencimento fica na mesma competência
     * e não pode ser antes de hoje. A troca de plano não mexe na mensalidade: vale a partir da próxima fatura.
     */
    public void alterarVencimento(LocalDate novoVencimento, LocalDate hoje) {
        if (quitadaEm != null) throw new ErroFinanceiro("Mensalidade quitada não pode ser alterada");
        if (!pagamentos.isEmpty()) throw new ErroFinanceiro("Mensalidade com pagamento não pode ser alterada");
        if (vencidaEm(hoje)) {
            throw new ErroFinanceiro("Mensalidade vencida não pode ser alterada: regularize antes");
        }
        if (novoVencimento == null) throw new ErroFinanceiro("Informe a data de vencimento");
        if (!YearMonth.from(novoVencimento).equals(competencia)) {
            throw new ErroFinanceiro("O vencimento deve cair dentro da competência " + competencia.format(
                    DateTimeFormatter.ofPattern("MM/yyyy")));
        }
        if (novoVencimento.isBefore(hoje)) {
            throw new ErroFinanceiro("O novo vencimento não pode ser antes de hoje");
        }
        vencimento = novoVencimento;
    }

    /** Só mensalidade em aberto (no prazo, sem pagamento) pode ser editada. */
    public boolean podeSerAlterada(LocalDate hoje) {
        return quitadaEm == null && pagamentos.isEmpty() && !vencidaEm(hoje);
    }

    public Dinheiro totalPago() {
        return pagamentos.stream().map(PagamentoMensalidade::valor).reduce(Dinheiro.ZERO, Dinheiro::mais);
    }

    public void atribuirId(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Long alunoId() { return alunoId; }
    public Long matriculaId() { return matriculaId; }
    public YearMonth competencia() { return competencia; }
    public Dinheiro valorOriginal() { return valorOriginal; }
    public LocalDate vencimento() { return vencimento; }
    public String cupom() { return cupom; }
    public Dinheiro desconto() { return desconto; }
    public Dinheiro principalAberto() { return principalAberto; }
    public Dinheiro encargosPendentes() { return encargosPendentes; }
    public Dinheiro multaCobrada() { return multaCobrada; }
    public Dinheiro jurosCobrados() { return jurosCobrados; }
    public LocalDate jurosCalculadosAte() { return jurosCalculadosAte; }
    public LocalDate quitadaEm() { return quitadaEm; }
    public List<PagamentoMensalidade> pagamentos() { return Collections.unmodifiableList(pagamentos); }
    public String plano() { return plano; }
}
