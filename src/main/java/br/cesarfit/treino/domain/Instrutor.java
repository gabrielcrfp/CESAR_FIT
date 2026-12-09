package br.cesarfit.treino.domain;

import java.util.Locale;

/** Profissional responsável pelas fichas. Inativo não recebe fichas novas. */
public class Instrutor {
    private Long id;
    private String nome;
    private Cref cref;
    private String especialidade;
    private String telefone;
    private boolean ativo;

    private Instrutor(Long id) {
        this.id = id;
    }

    /** Todo instrutor recém-cadastrado começa ativo; a situação só muda depois, na edição. */
    public static Instrutor cadastrar(String nome, String cref, String especialidade, String telefone) {
        Instrutor instrutor = new Instrutor(null);
        instrutor.alterar(nome, cref, especialidade, telefone, "ATIVO");
        return instrutor;
    }

    public void alterar(String nome, String cref, String especialidade, String telefone, String situacao) {
        if (Texto.vazio(nome)) throw new RegraDeTreinoViolada("Informe o nome do instrutor");
        String estado = Texto.limpo(situacao).toUpperCase(Locale.ROOT);
        if (!estado.isEmpty() && !estado.equals("ATIVO") && !estado.equals("INATIVO")) {
            throw new RegraDeTreinoViolada("Selecione a situação do instrutor");
        }
        this.nome = Texto.limpo(nome);
        this.cref = new Cref(cref);
        this.especialidade = Texto.vazio(especialidade) ? null : Texto.limpo(especialidade);
        this.telefone = Texto.vazio(telefone) ? null : Texto.limpo(telefone);
        this.ativo = !estado.equals("INATIVO");
    }

    public static Instrutor reconstituir(Long id, String nome, Cref cref, String especialidade, String telefone,
            boolean ativo) {
        Instrutor instrutor = new Instrutor(id);
        instrutor.nome = nome;
        instrutor.cref = cref;
        instrutor.especialidade = especialidade;
        instrutor.telefone = telefone;
        instrutor.ativo = ativo;
        return instrutor;
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public Cref cref() { return cref; }
    public String especialidade() { return especialidade; }
    public String telefone() { return telefone; }
    public boolean ativo() { return ativo; }
}
