package br.cesarfit.financeiro.domain;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Raiz de agregado: gasto da academia.
 * Regras: descrição de 3 a 120 caracteres; valor maior que zero; data não futura e no mês atual
 * ou no anterior (lançamento atrasado); manutenção exige fornecedor; despesa de mês anterior
 * ao atual está com a competência fechada e não pode ser editada nem excluída.
 */
public class Despesa {
    private Long id;
    private String descricao;
    private Dinheiro valor;
    private CategoriaDespesa categoria;
    private LocalDate data;
    private String fornecedor;
    private final Long recorrenciaId;

    public Despesa(Long id, String descricao, Dinheiro valor, CategoriaDespesa categoria, LocalDate data,
            String fornecedor, Long recorrenciaId) {
        this.recorrenciaId = recorrenciaId;
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.categoria = categoria;
        this.data = data;
        this.fornecedor = fornecedor;
    }

    public static Despesa registrar(String descricao, Dinheiro valor, CategoriaDespesa categoria, LocalDate data,
            String fornecedor, LocalDate hoje) {
        return registrar(descricao, valor, categoria, data, fornecedor, hoje, null);
    }

    /** Lançamento de uma despesa que se repete: guarda de qual repetição ela veio. */
    public static Despesa registrar(String descricao, Dinheiro valor, CategoriaDespesa categoria, LocalDate data,
            String fornecedor, LocalDate hoje, Long recorrenciaId) {
        Despesa despesa = new Despesa(null, null, null, null, null, null, recorrenciaId);
        despesa.aplicar(descricao, valor, categoria, data, fornecedor, hoje);
        return despesa;
    }

    public void alterar(String novaDescricao, Dinheiro novoValor, CategoriaDespesa novaCategoria, LocalDate novaData,
            String novoFornecedor, LocalDate hoje) {
        exigirCompetenciaAberta(hoje);
        aplicar(novaDescricao, novoValor, novaCategoria, novaData, novoFornecedor, hoje);
    }

    public void exigirCompetenciaAberta(LocalDate hoje) {
        if (!YearMonth.from(data).equals(YearMonth.from(hoje))) {
            throw new ErroFinanceiro("A competência " + YearMonth.from(data) + " está fechada: despesas de meses"
                    + " anteriores não podem ser alteradas nem excluídas");
        }
    }

    private void aplicar(String novaDescricao, Dinheiro novoValor, CategoriaDespesa novaCategoria,
            LocalDate novaData, String novoFornecedor, LocalDate hoje) {
        String texto = novaDescricao == null ? "" : novaDescricao.trim();
        if (texto.length() < 3 || texto.length() > 120) {
            throw new ErroFinanceiro("A descrição deve ter de 3 a 120 caracteres");
        }
        if (novoValor == null || !novoValor.positivo()) {
            throw new ErroFinanceiro("O valor da despesa deve ser maior que zero");
        }
        if (novaCategoria == null) throw new ErroFinanceiro("Selecione a categoria da despesa");
        if (novaData == null) throw new ErroFinanceiro("Informe a data da despesa");
        if (novaData.isAfter(hoje)) throw new ErroFinanceiro("A data da despesa não pode estar no futuro");
        if (YearMonth.from(novaData).isBefore(YearMonth.from(hoje).minusMonths(1))) {
            throw new ErroFinanceiro("Só é possível lançar despesas do mês atual ou do mês anterior");
        }
        String quem = novoFornecedor == null || novoFornecedor.isBlank() ? null : novoFornecedor.trim();
        if (novaCategoria.exigeFornecedor() && quem == null) {
            throw new ErroFinanceiro("Despesa de manutenção exige o fornecedor que prestou o serviço");
        }
        this.descricao = texto;
        this.valor = novoValor;
        this.categoria = novaCategoria;
        this.data = novaData;
        this.fornecedor = quem;
    }

    public boolean mesmaDe(String outraDescricao, Dinheiro outroValor, LocalDate outraData) {
        return descricao.equalsIgnoreCase(outraDescricao == null ? "" : outraDescricao.trim())
                && valor.equals(outroValor) && data.equals(outraData);
    }

    public void atribuirId(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String descricao() { return descricao; }
    public Dinheiro valor() { return valor; }
    public CategoriaDespesa categoria() { return categoria; }
    public LocalDate data() { return data; }
    public String fornecedor() { return fornecedor; }
    public Long recorrenciaId() { return recorrenciaId; }
}
