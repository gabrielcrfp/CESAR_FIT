package br.cesarfit.treino.domain;

/** Exercício do catálogo da academia. */
public class Exercicio {
    private Long id;
    private String nome;
    private GrupoMuscular grupo;
    private Nivel nivel;
    private Long equipamentoId;
    private String detalhes;

    private Exercicio(Long id) {
        this.id = id;
    }

    public static Exercicio cadastrar(String nome, String grupo, String nivel, Long equipamentoId, String detalhes) {
        Exercicio exercicio = new Exercicio(null);
        exercicio.alterar(nome, grupo, nivel, equipamentoId, detalhes);
        return exercicio;
    }

    public void alterar(String nome, String grupo, String nivel, Long equipamentoId, String detalhes) {
        if (Texto.vazio(nome)) throw new RegraDeTreinoViolada("Informe o nome do exercício");
        this.nome = Texto.limpo(nome);
        this.grupo = GrupoMuscular.de(grupo)
                .orElseThrow(() -> new RegraDeTreinoViolada("Selecione o grupo muscular do exercício"));
        this.nivel = Nivel.de(nivel)
                .orElseThrow(() -> new RegraDeTreinoViolada("Selecione um nível válido para o exercício"));
        this.equipamentoId = equipamentoId;
        this.detalhes = Texto.vazio(detalhes) ? null : Texto.limpo(detalhes);
    }

    /** Reconstrói um exercício já gravado (dados antigos podem ter grupo ou nível ausentes). */
    public static Exercicio reconstituir(Long id, String nome, GrupoMuscular grupo, Nivel nivel, Long equipamentoId,
            String detalhes) {
        Exercicio exercicio = new Exercicio(id);
        exercicio.nome = nome;
        exercicio.grupo = grupo;
        exercicio.nivel = nivel;
        exercicio.equipamentoId = equipamentoId;
        exercicio.detalhes = detalhes;
        return exercicio;
    }

    public boolean temMesmoNomeQue(Exercicio outro) {
        return Texto.normalizar(nome).equals(Texto.normalizar(outro.nome));
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public GrupoMuscular grupo() { return grupo; }
    public Nivel nivel() { return nivel; }
    public Long equipamentoId() { return equipamentoId; }
    public String detalhes() { return detalhes; }
}
