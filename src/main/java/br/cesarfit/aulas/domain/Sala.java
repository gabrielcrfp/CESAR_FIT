package br.cesarfit.aulas.domain;

/** Espaço físico onde as aulas acontecem. A capacidade limita as vagas das aulas agendadas nela. */
public class Sala {
    public static final int CAPACIDADE_MAXIMA = 200;

    private Long id;
    private String nome;
    private int capacidade;
    private String local;

    private Sala(Long id) {
        this.id = id;
    }

    public static Sala cadastrar(String nome, Integer capacidade, String local) {
        Sala sala = new Sala(null);
        sala.alterar(nome, capacidade, local);
        return sala;
    }

    public void alterar(String nome, Integer capacidade, String local) {
        if (Texto.vazio(nome)) throw new RegraDeAulaViolada("Informe o nome da sala");
        if (capacidade == null || capacidade < 1 || capacidade > CAPACIDADE_MAXIMA) {
            throw new RegraDeAulaViolada("A capacidade da sala deve ser um número inteiro entre 1 e " + CAPACIDADE_MAXIMA);
        }
        this.nome = Texto.limpo(nome);
        this.capacidade = capacidade;
        this.local = Texto.vazio(local) ? null : Texto.limpo(local);
    }

    public static Sala reconstituir(Long id, String nome, int capacidade, String local) {
        Sala sala = new Sala(id);
        sala.nome = nome;
        sala.capacidade = capacidade;
        sala.local = local;
        return sala;
    }

    public boolean mesmoNome(String outro) {
        return Texto.iguais(nome, outro);
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public int capacidade() { return capacidade; }
    public String local() { return local; }
}
