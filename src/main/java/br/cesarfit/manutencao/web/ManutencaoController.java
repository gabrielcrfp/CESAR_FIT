package br.cesarfit.manutencao.web;

import br.cesarfit.manutencao.application.*;
import br.cesarfit.manutencao.domain.*;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/manutencao")
public class ManutencaoController {
    private final GerenciarEquipamentos equipamentos;
    private final RegistrarDefeito registrarDefeito;
    private final AbrirOrdem abrirOrdem;
    private final AcaoNaOrdem.Iniciar iniciar;
    private final AcaoNaOrdem.RegistrarIntervencao intervencao;
    private final AcaoNaOrdem.Concluir concluir;
    private final ConsultarManutencao consulta;

    public ManutencaoController(GerenciarEquipamentos equipamentos, RegistrarDefeito registrarDefeito,
            AbrirOrdem abrirOrdem, AcaoNaOrdem.Iniciar iniciar, AcaoNaOrdem.RegistrarIntervencao intervencao,
            AcaoNaOrdem.Concluir concluir, ConsultarManutencao consulta) {
        this.equipamentos = equipamentos;
        this.registrarDefeito = registrarDefeito;
        this.abrirOrdem = abrirOrdem;
        this.iniciar = iniciar;
        this.intervencao = intervencao;
        this.concluir = concluir;
        this.consulta = consulta;
    }

    public record EquipamentoDto(Long id, String nome, String patrimonio, String local, String situacao) {
        static EquipamentoDto de(Equipamento e) { return new EquipamentoDto(e.id(), e.nome(), e.patrimonio(), e.local(), e.situacao().name()); }
    }
    public record DefeitoDto(Long id, Long equipamentoId, String descricao, String gravidade, String situacao) {
        static DefeitoDto de(Defeito d) { return new DefeitoDto(d.id(), d.equipamentoId(), d.descricao(), d.gravidade().name(), d.situacao().name()); }
    }
    public record OrdemDto(Long id, Long defeitoId, Long equipamentoId, String responsavel, String prioridade, String estado, List<String> historico) {
        static OrdemDto de(OrdemDeManutencao o) { return new OrdemDto(o.id(), o.defeitoId(), o.equipamentoId(), o.responsavel(), o.prioridade().name(), o.estado().name(), o.historico()); }
    }
    public record PedidoEquipamento(String nome, String patrimonio, String local) {}
    public record PedidoDefeito(Long equipamentoId, String descricao, String gravidade) {}
    public record PedidoOrdem(Long defeitoId, String responsavel) {}
    public record PedidoTexto(String descricao) {}

    @GetMapping("/equipamentos") public List<EquipamentoDto> listarEquipamentos() { return consulta.equipamentos().stream().map(EquipamentoDto::de).toList(); }
    @PostMapping("/equipamentos") public EquipamentoDto criar(@RequestBody PedidoEquipamento p) { return EquipamentoDto.de(equipamentos.salvar(null, p.nome(), p.patrimonio(), p.local())); }
    @PutMapping("/equipamentos/{id}") public EquipamentoDto editar(@PathVariable Long id, @RequestBody PedidoEquipamento p) { return EquipamentoDto.de(equipamentos.salvar(id, p.nome(), p.patrimonio(), p.local())); }
    @DeleteMapping("/equipamentos/{id}") public void excluir(@PathVariable Long id) { equipamentos.excluir(id); }

    @GetMapping("/defeitos") public List<DefeitoDto> listarDefeitos() { return consulta.defeitos().stream().map(DefeitoDto::de).toList(); }
    @PostMapping("/defeitos") public DefeitoDto registrar(@RequestBody PedidoDefeito p) { return DefeitoDto.de(registrarDefeito.executar(p.equipamentoId(), p.descricao(), p.gravidade())); }

    @GetMapping("/ordens") public List<OrdemDto> listarOrdens() { return consulta.ordens().stream().map(OrdemDto::de).toList(); }
    @PostMapping("/ordens") public OrdemDto abrir(@RequestBody PedidoOrdem p) { return OrdemDto.de(abrirOrdem.executar(p.defeitoId(), p.responsavel())); }
    @PostMapping("/ordens/{id}/iniciar") public OrdemDto iniciar(@PathVariable Long id) { return OrdemDto.de(iniciar.executar(id, null)); }
    @PostMapping("/ordens/{id}/intervencoes") public OrdemDto intervir(@PathVariable Long id, @RequestBody PedidoTexto p) { return OrdemDto.de(intervencao.executar(id, p.descricao())); }
    @PostMapping("/ordens/{id}/concluir") public OrdemDto concluir(@PathVariable Long id) { return OrdemDto.de(concluir.executar(id, null)); }

    @ExceptionHandler(RegraDeManutencaoViolada.class)
    public ResponseEntity<Map<String, String>> erro(RegraDeManutencaoViolada e) {
        return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
    }
}
