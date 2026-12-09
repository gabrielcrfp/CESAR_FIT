package br.cesarfit.manutencao.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Ordem de manutenção aberta a partir de um defeito. Guarda o histórico de intervenções. */
public class OrdemDeManutencao {
    private Long id;
    private final Long defeitoId;
    private final Long equipamentoId;
    private final String responsavel;
    private final Prioridade prioridade;
    private EstadoOrdem estado;
    private final List<String> historico;

    public OrdemDeManutencao(Long id, Long defeitoId, Long equipamentoId, String responsavel, Prioridade prioridade,
            EstadoOrdem estado, List<String> historico) {
        if (responsavel == null || responsavel.isBlank()) throw new RegraDeManutencaoViolada("Informe o responsável");
        this.id = id;
        this.defeitoId = defeitoId;
        this.equipamentoId = equipamentoId;
        this.responsavel = responsavel.trim();
        this.prioridade = prioridade;
        this.estado = estado == null ? EstadoOrdem.ABERTA : estado;
        this.historico = new ArrayList<>(historico == null ? List.of() : historico);
    }

    /** Abre a ordem: o defeito vai para a ordem e a prioridade vem da estratégia. */
    public static OrdemDeManutencao abrir(Defeito defeito, String responsavel, RegraDePrioridade regra) {
        defeito.enviarParaOrdem();
        OrdemDeManutencao ordem = new OrdemDeManutencao(null, defeito.id(), defeito.equipamentoId(), responsavel,
                regra.definir(defeito), EstadoOrdem.ABERTA, null);
        ordem.anotar("Ordem aberta para " + ordem.responsavel);
        return ordem;
    }

    public void iniciar() {
        estado = estado.iniciar();
        anotar("Manutenção iniciada");
    }

    public void registrarIntervencao(String descricao) {
        if (estado == EstadoOrdem.CONCLUIDA) throw new RegraDeManutencaoViolada("Ordem já concluída");
        if (descricao == null || descricao.isBlank()) throw new RegraDeManutencaoViolada("Descreva a intervenção");
        anotar(descricao.trim());
    }

    public void concluir() {
        estado = estado.concluir();
        anotar("Manutenção concluída");
    }

    private void anotar(String texto) {
        historico.add(LocalDate.now() + " - " + texto);
    }

    public void identificar(Long id) { this.id = id; }
    public Long id() { return id; }
    public Long defeitoId() { return defeitoId; }
    public Long equipamentoId() { return equipamentoId; }
    public String responsavel() { return responsavel; }
    public Prioridade prioridade() { return prioridade; }
    public EstadoOrdem estado() { return estado; }
    public List<String> historico() { return List.copyOf(historico); }
}
