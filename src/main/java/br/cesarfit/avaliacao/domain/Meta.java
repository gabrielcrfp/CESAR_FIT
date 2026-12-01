package br.cesarfit.avaliacao.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Raiz do agregado Meta. Referencia a avaliação inicial por ID. */
public class Meta {
    private Long id;
    private final Long alunoId;
    private final Medida medida;
    private final double valorInicial;
    private final double valorAlvo;
    private final Long avaliacaoInicialId;
    private EstadoMeta estado;
    private Progresso progresso;
    private final List<ProgressoMeta> historico;

    private Meta(Long id, Long alunoId, Medida medida, double valorInicial, double valorAlvo,
            Long avaliacaoInicialId, EstadoMeta estado, Progresso progresso, List<ProgressoMeta> historico) {
        this.id = id;
        this.alunoId = alunoId;
        this.medida = medida;
        this.valorInicial = valorInicial;
        this.valorAlvo = valorAlvo;
        this.avaliacaoInicialId = avaliacaoInicialId;
        this.estado = estado;
        this.progresso = progresso;
        this.historico = new ArrayList<>(historico);
    }

    public static Meta criar(Long alunoId, String nomeMedida, double valorAlvo, Avaliacao inicial) {
        if (alunoId == null) throw new ErroDeNegocio("Aluno é obrigatório");
        if (nomeMedida == null || nomeMedida.isBlank()) throw new ErroDeNegocio("Medida é obrigatória");
        if (!Double.isFinite(valorAlvo) || valorAlvo <= 0) {
            throw new ErroDeNegocio("O valor alvo deve ser maior que zero");
        }
        if (inicial == null || !alunoId.equals(inicial.alunoId()) || !inicial.medida().temNome(nomeMedida)
                || inicial.valor().quantia() == valorAlvo) {
            throw new ErroDeNegocio("Avaliação inicial incompatível ou igual ao alvo");
        }
        return new Meta(null, alunoId, inicial.medida(), inicial.valor().quantia(), valorAlvo, inicial.id(),
                EstadoMeta.ATIVA, Progresso.ZERO, List.of());
    }

    /** Reconstrói uma meta já gravada. */
    public static Meta reconstituir(Long id, Long alunoId, Medida medida, double valorInicial, double valorAlvo,
            Long avaliacaoInicialId, EstadoMeta estado, Progresso progresso, List<ProgressoMeta> historico) {
        return new Meta(id, alunoId, medida, valorInicial, valorAlvo, avaliacaoInicialId, estado, progresso, historico);
    }

    /** Recalcula progresso e estado; se regredir abaixo de 100, a meta volta para ATIVA. */
    public ProgressoMeta registrarProgresso(Avaliacao avaliacao, CalculoProgresso calculo) {
        if (!alunoId.equals(avaliacao.alunoId()) || !avaliacao.medida().temNome(medida.nome())
                || avaliacao.id() <= avaliacaoInicialId) {
            throw new ErroDeNegocio("Selecione avaliação posterior da mesma medida e aluno");
        }
        progresso = new Progresso(calculo.calcular(valorInicial, valorAlvo, avaliacao.valor().quantia()));
        estado = progresso.estado();
        ProgressoMeta registro = new ProgressoMeta(null, avaliacao.id(), progresso, LocalDateTime.now());
        historico.add(registro);
        return registro;
    }

    /** Chamado pelo repositório ao gravar. */
    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Long alunoId() { return alunoId; }
    public Medida medida() { return medida; }
    public double valorInicial() { return valorInicial; }
    public double valorAlvo() { return valorAlvo; }
    public Long avaliacaoInicialId() { return avaliacaoInicialId; }
    public EstadoMeta estado() { return estado; }
    public Progresso progresso() { return progresso; }
    /** Cópia somente leitura; a lista interna não é exposta. */
    public List<ProgressoMeta> historico() { return List.copyOf(historico); }
}
