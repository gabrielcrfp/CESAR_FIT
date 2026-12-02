package br.cesarfit.financeiro.domain;

/** Strategy: como a academia cobra o atraso. A mensalidade não precisa saber a fórmula. */
public interface PoliticaDeEncargos {

    /** Multa cobrada uma única vez, quando a mensalidade passa a estar vencida. */
    Dinheiro multa(Dinheiro principal);

    /** Juros de mora sobre o principal ainda em aberto, por uma quantidade de dias. */
    Dinheiro juros(Dinheiro principal, long dias);
}
