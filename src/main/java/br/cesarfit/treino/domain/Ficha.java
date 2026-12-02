package br.cesarfit.treino.domain;

import java.time.LocalDate;
import java.util.*;

/** Raiz do agregado Ficha de treino: o que o aluno deve executar, em que divisões e por quanto tempo. */
public class Ficha {
    public static final int MAXIMO_POR_DIVISAO = 10;
    public static final int MAXIMO_OBSERVACOES = 1000;

    private Long id;
    private final Long alunoId;
    private String titulo;
    private Long instrutorId;
    private Objetivo objetivo;
    private String observacoes;
    private Vigencia vigencia;
    private List<ItemPrescrito> itens;
    private String justificativaNivel;
    private EstadoFicha estado;

    private Ficha(Long id, Long alunoId, EstadoFicha estado) {
        this.id = id;
        this.alunoId = alunoId;
        this.estado = estado;
        this.itens = List.of();
    }

    /** Prescreve uma ficha nova, que já nasce vigente. */
    public static Ficha prescrever(Long alunoId, Nivel nivelAluno, boolean alunoAtivo, DadosDaFicha dados) {
        if (alunoId == null) throw new RegraDeTreinoViolada("Selecione o aluno");
        if (!alunoAtivo) throw new RegraDeTreinoViolada("Aluno inativo não pode receber ficha");
        Ficha ficha = new Ficha(null, alunoId, EstadoFicha.VIGENTE);
        ficha.aplicar(dados, nivelAluno, null);
        return ficha;
    }

    /** Altera o conteúdo. O instrutor atual pode ser mantido mesmo que tenha ficado inativo. */
    public void alterar(Nivel nivelAluno, DadosDaFicha dados) {
        if (estado == EstadoFicha.SUBSTITUIDA) {
            throw new RegraDeTreinoViolada("Ficha substituída não pode ser alterada; use Renovar para criar uma nova a partir dela");
        }
        aplicar(dados, nivelAluno, instrutorId);
    }

    /** Uma ficha nova do mesmo aluno tira esta de vigência. */
    public void substituir() {
        estado = EstadoFicha.SUBSTITUIDA;
    }

    public void garantirQuePodeSerExcluida() {
        if (estado == EstadoFicha.VIGENTE) {
            throw new RegraDeTreinoViolada("A ficha vigente do aluno não pode ser excluída; edite-a ou crie uma nova ficha para substituí-la");
        }
    }

    public boolean vigente() {
        return estado == EstadoFicha.VIGENTE;
    }

    public boolean vencidaEm(LocalDate data) {
        return vigente() && vigencia != null && vigencia.vencidaEm(data);
    }

    public boolean usaExercicio(Long exercicioId) {
        return itens.stream().anyMatch(item -> item.exercicioId().equals(exercicioId));
    }

    /** Resumo curto usado em listagens e buscas. */
    public String resumo() {
        String divisoes = String.join(", ", itens.stream().map(i -> "Treino " + i.divisao()).distinct().sorted().toList());
        return (objetivo == null ? "Sem objetivo" : objetivo.rotulo()) + " · " + itens.size() + " exercício(s)"
                + (divisoes.isEmpty() ? "" : " · " + divisoes);
    }

    private void aplicar(DadosDaFicha dados, Nivel nivelAluno, Long instrutorAtual) {
        if (Texto.vazio(dados.titulo())) throw new RegraDeTreinoViolada("Informe o título da ficha");
        Instrutor instrutor = dados.instrutor();
        if (instrutor == null) throw new RegraDeTreinoViolada("Selecione o instrutor responsável pela ficha");
        if (!instrutor.ativo() && !instrutor.id().equals(instrutorAtual)) {
            throw new RegraDeTreinoViolada("O instrutor " + instrutor.nome() + " está inativo");
        }
        Objetivo objetivoEscolhido = Objetivo.de(dados.objetivo())
                .orElseThrow(() -> new RegraDeTreinoViolada("Selecione o objetivo da ficha"));
        String obs = Texto.limpo(dados.observacoes());
        if (obs.length() > MAXIMO_OBSERVACOES) throw new RegraDeTreinoViolada("As observações devem ter até 1000 caracteres");
        if (dados.vigencia() == null) throw new RegraDeTreinoViolada("Informe a vigência da ficha");

        List<ItemPrescrito> novosItens = List.copyOf(dados.itens());
        if (novosItens.isEmpty()) throw new RegraDeTreinoViolada("Selecione ao menos um exercício para a ficha");
        Set<Long> exercicios = new HashSet<>();
        Map<Divisao, Integer> porDivisao = new EnumMap<>(Divisao.class);
        List<String> acimaDoNivel = new ArrayList<>();
        for (ItemPrescrito item : novosItens) {
            Exercicio exercicio = dados.exercicios().get(item.exercicioId());
            if (!exercicios.add(item.exercicioId())) {
                throw new RegraDeTreinoViolada("O exercício " + exercicio.nome() + " foi adicionado mais de uma vez");
            }
            if (porDivisao.merge(item.divisao(), 1, Integer::sum) > MAXIMO_POR_DIVISAO) {
                throw new RegraDeTreinoViolada("O treino " + item.divisao() + " pode ter no máximo " + MAXIMO_POR_DIVISAO + " exercícios");
            }
            if (!nivelAluno.comporta(exercicio.nivel())) acimaDoNivel.add(exercicio.nome());
        }
        String justificativa = Texto.limpo(dados.justificativaNivel());
        if (!acimaDoNivel.isEmpty()) {
            if (justificativa.isEmpty()) {
                throw new RegraDeTreinoViolada("O nível do exercício " + String.join(", ", acimaDoNivel)
                        + " não é compatível com o aluno. Informe uma justificativa para prescrevê-lo");
            }
            if (justificativa.length() > ItemPrescrito.MAXIMO_OBSERVACAO) {
                throw new RegraDeTreinoViolada("A justificativa deve ter até 200 caracteres");
            }
        }

        this.titulo = Texto.limpo(dados.titulo());
        this.instrutorId = instrutor.id();
        this.objetivo = objetivoEscolhido;
        this.observacoes = obs.isEmpty() ? null : obs;
        this.vigencia = dados.vigencia();
        this.itens = novosItens;
        this.justificativaNivel = acimaDoNivel.isEmpty() ? null : justificativa;
    }

    /** Reconstrói uma ficha já gravada; fichas antigas podem não ter objetivo ou vigência. */
    public static Ficha reconstituir(Long id, Long alunoId, String titulo, Long instrutorId, Objetivo objetivo,
            String observacoes, Vigencia vigencia, List<ItemPrescrito> itens, String justificativaNivel,
            EstadoFicha estado) {
        Ficha ficha = new Ficha(id, alunoId, estado);
        ficha.titulo = titulo;
        ficha.instrutorId = instrutorId;
        ficha.objetivo = objetivo;
        ficha.observacoes = observacoes;
        ficha.vigencia = vigencia;
        ficha.itens = List.copyOf(itens);
        ficha.justificativaNivel = justificativaNivel;
        return ficha;
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Long alunoId() { return alunoId; }
    public String titulo() { return titulo; }
    public Long instrutorId() { return instrutorId; }
    public Objetivo objetivo() { return objetivo; }
    public String observacoes() { return observacoes; }
    public Vigencia vigencia() { return vigencia; }
    public List<ItemPrescrito> itens() { return itens; }
    public String justificativaNivel() { return justificativaNivel; }
    public EstadoFicha estado() { return estado; }
}
