package br.cesarfit.avaliacao.domain;

/** Comentário do avaliador sobre uma avaliação. Só existe dentro do agregado Avaliacao. */
public class Feedback {
    public static final int TAMANHO_MAXIMO = 2000;

    private Long id;
    private final String texto;

    public Feedback(String texto) {
        this(null, texto);
    }

    public Feedback(Long id, String texto) {
        if (texto == null || texto.isBlank()) throw new ErroDeNegocio("Texto do feedback é obrigatório");
        String limpo = texto.strip();
        if (limpo.length() > TAMANHO_MAXIMO) {
            throw new ErroDeNegocio("O texto do feedback deve ter até 2000 caracteres");
        }
        this.id = id;
        this.texto = limpo;
    }

    /** Chamado pelo repositório ao gravar. */
    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public String texto() { return texto; }
}
