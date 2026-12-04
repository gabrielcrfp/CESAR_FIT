package br.cesarfit.manutencao.domain;

/** Defeito relatado em um equipamento. */
public class Defeito {
    public enum Situacao { REGISTRADO, EM_ORDEM, RESOLVIDO }

    private Long id;
    private final Long equipamentoId;
    private final String descricao;
    private final Gravidade gravidade;
    private Situacao situacao;

    public Defeito(Long id, Long equipamentoId, String descricao, Gravidade gravidade, Situacao situacao) {
        if (equipamentoId == null) throw new RegraDeManutencaoViolada("Informe o equipamento");
        if (descricao == null || descricao.isBlank()) throw new RegraDeManutencaoViolada("Descreva o defeito");
        if (gravidade == null) throw new RegraDeManutencaoViolada("Informe a gravidade");
        this.id = id;
        this.equipamentoId = equipamentoId;
        this.descricao = descricao.trim();
        this.gravidade = gravidade;
        this.situacao = situacao == null ? Situacao.REGISTRADO : situacao;
    }

    public void enviarParaOrdem() {
        if (situacao != Situacao.REGISTRADO) throw new RegraDeManutencaoViolada("Este defeito já tem ordem de manutenção");
        situacao = Situacao.EM_ORDEM;
    }

    public void resolver() { situacao = Situacao.RESOLVIDO; }

    public void identificar(Long id) { this.id = id; }
    public Long id() { return id; }
    public Long equipamentoId() { return equipamentoId; }
    public String descricao() { return descricao; }
    public Gravidade gravidade() { return gravidade; }
    public Situacao situacao() { return situacao; }
}
