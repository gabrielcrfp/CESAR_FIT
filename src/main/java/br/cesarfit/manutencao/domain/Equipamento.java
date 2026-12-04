package br.cesarfit.manutencao.domain;

/** Equipamento da academia. Fica BLOQUEADO enquanto houver ordem de manutenção aberta. */
public class Equipamento {
    public enum Situacao { DISPONIVEL, BLOQUEADO }

    private Long id;
    private String nome;
    private String patrimonio;
    private String local;
    private Situacao situacao;

    public Equipamento(Long id, String nome, String patrimonio, String local, Situacao situacao) {
        if (nome == null || nome.isBlank()) throw new RegraDeManutencaoViolada("Informe o nome do equipamento");
        if (patrimonio == null || patrimonio.isBlank()) throw new RegraDeManutencaoViolada("Informe o patrimônio");
        this.id = id;
        this.nome = nome.trim();
        this.patrimonio = patrimonio.trim();
        this.local = local == null ? "" : local.trim();
        this.situacao = situacao == null ? Situacao.DISPONIVEL : situacao;
    }

    public void bloquear() {
        if (situacao == Situacao.BLOQUEADO) throw new RegraDeManutencaoViolada("Equipamento já está em manutenção");
        situacao = Situacao.BLOQUEADO;
    }

    public void liberar() {
        situacao = Situacao.DISPONIVEL;
    }

    public void identificar(Long id) { this.id = id; }
    public Long id() { return id; }
    public String nome() { return nome; }
    public String patrimonio() { return patrimonio; }
    public String local() { return local; }
    public Situacao situacao() { return situacao; }
}
