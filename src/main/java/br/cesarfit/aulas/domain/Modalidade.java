package br.cesarfit.aulas.domain;

/** Tipo de aula coletiva oferecida (Yoga, Spinning...). O nome não se repete. */
public class Modalidade {
    private Long id;
    private String nome;
    private String descricao;
    private Integer duracaoMinutos;

    private Modalidade(Long id) {
        this.id = id;
    }

    public static Modalidade cadastrar(String nome, String descricao, Integer duracaoMinutos) {
        Modalidade modalidade = new Modalidade(null);
        modalidade.alterar(nome, descricao, duracaoMinutos);
        return modalidade;
    }

    public void alterar(String nome, String descricao, Integer duracaoMinutos) {
        if (Texto.vazio(nome)) throw new RegraDeAulaViolada("Informe o nome da modalidade");
        if (Texto.limpo(nome).length() > 60) throw new RegraDeAulaViolada("O nome da modalidade deve ter até 60 caracteres");
        if (duracaoMinutos != null
                && (duracaoMinutos < PeriodoAula.DURACAO_MINIMA || duracaoMinutos > PeriodoAula.DURACAO_MAXIMA)) {
            throw new RegraDeAulaViolada("A duração da modalidade deve ficar entre 15 e 240 minutos");
        }
        this.nome = Texto.limpo(nome);
        this.descricao = Texto.vazio(descricao) ? null : Texto.limpo(descricao);
        this.duracaoMinutos = duracaoMinutos;
    }

    public static Modalidade reconstituir(Long id, String nome, String descricao, Integer duracaoMinutos) {
        Modalidade modalidade = new Modalidade(id);
        modalidade.nome = nome;
        modalidade.descricao = descricao;
        modalidade.duracaoMinutos = duracaoMinutos;
        return modalidade;
    }

    public boolean mesmoNome(String outro) {
        return Texto.iguais(nome, outro);
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public String descricao() { return descricao; }
    public Integer duracaoMinutos() { return duracaoMinutos; }
}
