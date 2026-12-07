package br.cesarfit.treino.domain;

/** Exercício do catálogo da academia. */
public class Exercicio {
    private Long id;
    private String nome;
    private GrupoMuscular grupo;
    private Long equipamentoId;
    private String detalhes;
    private Demonstracao demonstracao;

    private Exercicio(Long id) {
        this.id = id;
    }

    public static Exercicio cadastrar(String nome, String grupo, Long equipamentoId, String detalhes) {
        Exercicio exercicio = new Exercicio(null);
        exercicio.alterar(nome, grupo, equipamentoId, detalhes);
        return exercicio;
    }

    public void alterar(String nome, String grupo, Long equipamentoId, String detalhes) {
        if (Texto.vazio(nome)) throw new RegraDeTreinoViolada("Informe o nome do exercício");
        this.nome = Texto.limpo(nome);
        this.grupo = GrupoMuscular.de(grupo)
                .orElseThrow(() -> new RegraDeTreinoViolada("Selecione o grupo muscular do exercício"));
        this.equipamentoId = equipamentoId;
        this.detalhes = Texto.vazio(detalhes) ? null : Texto.limpo(detalhes);
    }

    /** Reconstrói um exercício já gravado (dados antigos podem ter o grupo ausente). */
    public static Exercicio reconstituir(Long id, String nome, GrupoMuscular grupo, Long equipamentoId,
            String detalhes) {
        return reconstituir(id, nome, grupo, equipamentoId, detalhes, null);
    }

    public static Exercicio reconstituir(Long id, String nome, GrupoMuscular grupo, Long equipamentoId,
            String detalhes, Demonstracao demonstracao) {
        Exercicio exercicio = new Exercicio(id);
        exercicio.nome = nome;
        exercicio.grupo = grupo;
        exercicio.equipamentoId = equipamentoId;
        exercicio.detalhes = detalhes;
        exercicio.demonstracao = demonstracao;
        return exercicio;
    }

    public boolean temMesmoNomeQue(Exercicio outro) {
        return Texto.normalizar(nome).equals(Texto.normalizar(outro.nome));
    }

    /** Define (ou remove, com null) a animação de execução. */
    public void demonstrarCom(Demonstracao demonstracao) {
        this.demonstracao = demonstracao;
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public GrupoMuscular grupo() { return grupo; }
    public Long equipamentoId() { return equipamentoId; }
    public String detalhes() { return detalhes; }
    public Demonstracao demonstracao() { return demonstracao; }
}
