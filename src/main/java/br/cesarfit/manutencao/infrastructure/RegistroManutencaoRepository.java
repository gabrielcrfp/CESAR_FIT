package br.cesarfit.manutencao.infrastructure;

import br.cesarfit.VinculosDeEquipamento;
import org.springframework.beans.factory.ObjectProvider;
import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.manutencao.domain.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador JPA: guarda equipamentos, defeitos e ordens na tabela `registro`
 * (tipos "equipamento", "defeito" e "ordem"), assim os dados antigos continuam valendo
 * e o módulo de Treino segue enxergando o equipamento bloqueado.
 */
@Component
@Transactional
public class RegistroManutencaoRepository implements ManutencaoRepository {
    private final Repositorio repo;
    private final ObjectProvider<VinculosDeEquipamento> vinculos;

    public RegistroManutencaoRepository(Repositorio repo, ObjectProvider<VinculosDeEquipamento> vinculos) {
        this.repo = repo;
        this.vinculos = vinculos;
    }

    private Optional<Registro> registro(Long id, String tipo) {
        return id == null ? Optional.empty() : repo.findById(id).filter(r -> tipo.equals(r.tipo));
    }

    private static String campo(Registro r, String k) {
        return Objects.toString(r.campos.get(k), "").trim();
    }

    // ---------- Equipamento
    @Override public Optional<Equipamento> equipamento(Long id) { return registro(id, "equipamento").map(this::equipamento); }
    @Override public List<Equipamento> equipamentos() { return repo.findByTipoOrderByIdAsc("equipamento").stream().map(this::equipamento).toList(); }

    private Equipamento equipamento(Registro r) {
        String patrimonio = campo(r, "patrimonio").isEmpty() ? "SEM-" + r.id : campo(r, "patrimonio");
        return new Equipamento(r.id, r.nome, patrimonio, campo(r, "local"),
                "BLOQUEADO".equals(r.estado) ? Equipamento.Situacao.BLOQUEADO : Equipamento.Situacao.DISPONIVEL);
    }

    @Override
    public Equipamento salvar(Equipamento e) {
        Registro r = registro(e.id(), "equipamento").orElseGet(() -> new Registro("equipamento", "", 0, null, "", ""));
        r.nome = e.nome();
        r.estado = e.situacao().name();
        r.campos.put("patrimonio", e.patrimonio());
        r.campos.put("local", e.local());
        e.identificar(repo.save(r).id);
        return e;
    }

    @Override
    public boolean patrimonioEmUso(String patrimonio, Long ignorarId) {
        return repo.findByTipoOrderByIdAsc("equipamento").stream()
                .anyMatch(r -> !Objects.equals(r.id, ignorarId) && campo(r, "patrimonio").equalsIgnoreCase(patrimonio));
    }

    @Override
    public boolean equipamentoTemHistorico(Long id) {
        String texto = String.valueOf(id);
        return !repo.findByTipoAndReferenciaOrderByIdAsc("defeito", id).isEmpty()
                || vinculos.stream().anyMatch(v -> v.existemPara(id))
                || repo.findAll().stream().anyMatch(r -> texto.equals(r.campos.get("equipamentoId"))
                        || Arrays.asList(r.campos.getOrDefault("equipamentoIds", "").split(",")).contains(texto));
    }

    @Override public void excluirEquipamento(Long id) { repo.deleteById(id); }

    // ---------- Defeito
    @Override public Optional<Defeito> defeito(Long id) { return registro(id, "defeito").map(this::defeito); }
    @Override public List<Defeito> defeitos() { return repo.findByTipoOrderByIdAsc("defeito").stream().map(this::defeito).toList(); }

    private Defeito defeito(Registro r) {
        Gravidade g;
        try { g = Gravidade.de(campo(r, "gravidade")); } catch (RegraDeManutencaoViolada e) { g = Gravidade.MEDIA; }
        Defeito.Situacao s;
        try { s = Defeito.Situacao.valueOf(r.estado); } catch (RuntimeException e) { s = Defeito.Situacao.REGISTRADO; }
        return new Defeito(r.id, r.referencia, r.nome, g, s);
    }

    @Override
    public Defeito salvar(Defeito d) {
        Registro r = registro(d.id(), "defeito").orElseGet(() -> new Registro("defeito", "", 0, d.equipamentoId(), "", ""));
        r.nome = d.descricao();
        r.estado = d.situacao().name();
        r.campos.put("gravidade", d.gravidade().name());
        d.identificar(repo.save(r).id);
        return d;
    }

    // ---------- Ordem
    @Override public Optional<OrdemDeManutencao> ordem(Long id) { return registro(id, "ordem").map(this::ordem); }
    @Override public List<OrdemDeManutencao> ordens() { return repo.findByTipoOrderByIdAsc("ordem").stream().map(this::ordem).toList(); }

    private OrdemDeManutencao ordem(Registro r) {
        Long equipamentoId = campo(r, "equipamento").isEmpty()
                ? registro(r.referencia, "defeito").map(d -> d.referencia).orElse(null)
                : Long.valueOf(campo(r, "equipamento"));
        String responsavel = campo(r, "responsavel").isEmpty() ? "Não informado" : campo(r, "responsavel");
        Prioridade p;
        try { p = Prioridade.valueOf(campo(r, "prioridade")); } catch (RuntimeException e) { p = Prioridade.MEDIA; }
        EstadoOrdem estado;
        try { estado = EstadoOrdem.valueOf(r.estado); } catch (RuntimeException e) { estado = EstadoOrdem.ABERTA; }
        List<String> historico = r.detalhe == null || r.detalhe.isBlank() ? List.of() : List.of(r.detalhe.split("\n"));
        return new OrdemDeManutencao(r.id, r.referencia, equipamentoId, responsavel, p, estado, historico);
    }

    @Override
    public OrdemDeManutencao salvar(OrdemDeManutencao o) {
        Registro r = registro(o.id(), "ordem").orElseGet(() -> new Registro("ordem", "", 0, o.defeitoId(), "", ""));
        r.nome = "Ordem - " + o.responsavel();
        r.estado = o.estado().name();
        r.detalhe = String.join("\n", o.historico());
        r.campos.put("responsavel", o.responsavel());
        r.campos.put("prioridade", o.prioridade().name());
        r.campos.put("equipamento", String.valueOf(o.equipamentoId()));
        o.identificar(repo.save(r).id);
        return o;
    }
}
