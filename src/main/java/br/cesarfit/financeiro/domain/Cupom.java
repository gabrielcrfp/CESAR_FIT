package br.cesarfit.financeiro.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Raiz de agregado: cupom de desconto aplicado em mensalidades.
 * Regras: código de 4 a 20 letras ou números (único, conferido pelo caso de uso); desconto de 1% a 50%;
 * validade a partir de hoje; limite de usos de pelo menos 1; pode ser desativado, mas não reativado.
 * Alteração: desativado não muda; o desconto só muda enquanto o cupom não foi usado; o limite não fica
 * abaixo dos usos já feitos. Exclusão: só de cupom nunca usado (o usado é desativado, para manter o histórico).
 */
public class Cupom {
    public static final int DESCONTO_MAXIMO = 50;
    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Long id;
    private final String codigo;
    private int percentual;
    private LocalDate validade;
    private int limiteDeUsos;
    private int usos;
    private boolean ativo;

    public Cupom(Long id, String codigo, int percentual, LocalDate validade, int limiteDeUsos, int usos,
            boolean ativo) {
        this.id = id;
        this.codigo = codigo;
        this.percentual = percentual;
        this.validade = validade;
        this.limiteDeUsos = limiteDeUsos;
        this.usos = usos;
        this.ativo = ativo;
    }

    public static Cupom criar(String codigo, Integer percentual, LocalDate validade, Integer limiteDeUsos,
            LocalDate hoje) {
        String normalizado = normalizar(codigo);
        if (!normalizado.matches("[A-Z0-9]{4,20}")) {
            throw new ErroFinanceiro("O código deve ter de 4 a 20 letras ou números, sem espaços");
        }
        if (percentual == null || percentual < 1 || percentual > DESCONTO_MAXIMO) {
            throw new ErroFinanceiro("O desconto deve ser de 1% a " + DESCONTO_MAXIMO + "%");
        }
        if (validade == null) throw new ErroFinanceiro("Informe a validade do cupom");
        if (validade.isBefore(hoje)) throw new ErroFinanceiro("A validade deve ser hoje ou uma data futura");
        if (limiteDeUsos == null || limiteDeUsos < 1) throw new ErroFinanceiro("O limite de usos deve ser de pelo menos 1");
        return new Cupom(null, normalizado, percentual, validade, limiteDeUsos, 0, true);
    }

    public static String normalizar(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }

    public SituacaoCupom situacao(LocalDate hoje) {
        if (!ativo) return SituacaoCupom.DESATIVADO;
        if (hoje.isAfter(validade)) return SituacaoCupom.EXPIRADO;
        if (usos >= limiteDeUsos) return SituacaoCupom.ESGOTADO;
        return SituacaoCupom.ATIVO;
    }

    void registrarUso(LocalDate hoje) {
        switch (situacao(hoje)) {
            case DESATIVADO -> throw new ErroFinanceiro("O cupom " + codigo + " está desativado");
            case EXPIRADO -> throw new ErroFinanceiro("O cupom " + codigo + " expirou em " + validade.format(BR));
            case ESGOTADO -> throw new ErroFinanceiro("O cupom " + codigo + " já atingiu o limite de "
                    + limiteDeUsos + " uso(s)");
            case ATIVO -> usos++;
        }
    }

    public void alterar(Integer novoPercentual, LocalDate novaValidade, Integer novoLimite, LocalDate hoje) {
        if (!ativo) throw new ErroFinanceiro("Cupom desativado não pode ser alterado");
        if (novoPercentual == null || novoPercentual < 1 || novoPercentual > DESCONTO_MAXIMO) {
            throw new ErroFinanceiro("O desconto deve ser de 1% a " + DESCONTO_MAXIMO + "%");
        }
        if (usos > 0 && novoPercentual != percentual) {
            throw new ErroFinanceiro("O desconto não pode mudar depois que o cupom foi usado");
        }
        if (novaValidade == null) throw new ErroFinanceiro("Informe a validade do cupom");
        if (novaValidade.isBefore(hoje)) throw new ErroFinanceiro("A validade deve ser hoje ou uma data futura");
        if (novoLimite == null || novoLimite < 1) throw new ErroFinanceiro("O limite de usos deve ser de pelo menos 1");
        if (novoLimite < usos) {
            throw new ErroFinanceiro("O limite não pode ser menor que os " + usos + " uso(s) já feitos");
        }
        percentual = novoPercentual;
        validade = novaValidade;
        limiteDeUsos = novoLimite;
    }

    public void exigirQuePodeSerExcluido() {
        if (usos > 0) throw new ErroFinanceiro("Cupom já usado não pode ser excluído: desative-o");
    }

    public void desativar() {
        if (!ativo) throw new ErroFinanceiro("O cupom já está desativado");
        ativo = false;
    }

    public void atribuirId(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String codigo() { return codigo; }
    public int percentual() { return percentual; }
    public LocalDate validade() { return validade; }
    public int limiteDeUsos() { return limiteDeUsos; }
    public int usos() { return usos; }
    public boolean ativo() { return ativo; }
}
