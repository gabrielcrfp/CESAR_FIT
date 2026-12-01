package br.cesarfit.avaliacao.web.rest;

import br.cesarfit.avaliacao.application.ConsultarMetas;
import br.cesarfit.avaliacao.application.CriarMeta;
import br.cesarfit.avaliacao.application.HistoricoProgressoIterator;
import br.cesarfit.avaliacao.application.RegistrarProgresso;
import br.cesarfit.avaliacao.application.comandos.CriarMetaComando;
import br.cesarfit.avaliacao.application.comandos.RegistrarProgressoComando;
import br.cesarfit.avaliacao.domain.EstadoMeta;
import br.cesarfit.avaliacao.domain.Meta;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MetaController {
    public record NovaMeta(Long alunoId, String medida, Double valorAlvo, Long avaliacaoInicialId) {
    }

    public record NovoProgresso(Long avaliacaoId) {
    }

    public record RegistroDto(Long avaliacaoId, double percentual, LocalDateTime registradoEm) {
    }

    public record MetaDto(Long id, Long alunoId, String medida, String unidade, double valorInicial,
            double valorAlvo, Long avaliacaoInicialId, double progresso, EstadoMeta estado,
            List<RegistroDto> historico) {
        static MetaDto de(Meta meta) {
            List<RegistroDto> historico = new ArrayList<>();
            new HistoricoProgressoIterator(meta).forEachRemaining(p -> historico.add(
                    new RegistroDto(p.avaliacaoId(), p.progresso().percentual(), p.registradoEm())));
            return new MetaDto(meta.id(), meta.alunoId(), meta.medida().nome(), meta.medida().unidade(),
                    meta.valorInicial(), meta.valorAlvo(), meta.avaliacaoInicialId(),
                    meta.progresso().percentual(), meta.estado(), historico);
        }
    }

    /** Alerta: só na regressão. Sugestão: só quando a meta acabou de ser atingida. */
    public record ProgressoDto(MetaDto meta, String alerta, String sugestao) {
    }

    private final CriarMeta criarMeta;
    private final RegistrarProgresso registrarProgresso;
    private final ConsultarMetas consultarMetas;

    public MetaController(CriarMeta criarMeta, RegistrarProgresso registrarProgresso, ConsultarMetas consultarMetas) {
        this.criarMeta = criarMeta;
        this.registrarProgresso = registrarProgresso;
        this.consultarMetas = consultarMetas;
    }

    @PostMapping("/api/metas")
    public MetaDto criar(@RequestBody NovaMeta pedido) {
        return MetaDto.de(criarMeta.executar(new CriarMetaComando(pedido.alunoId(), pedido.medida(),
                pedido.valorAlvo(), pedido.avaliacaoInicialId())));
    }

    @GetMapping("/api/alunos/{id}/metas")
    public List<MetaDto> listar(@PathVariable Long id) {
        return consultarMetas.doAluno(id).stream().map(MetaDto::de).toList();
    }

    @PostMapping("/api/metas/{id}/progressos")
    public ProgressoDto registrarProgresso(@PathVariable Long id, @RequestBody NovoProgresso pedido) {
        var resultado = registrarProgresso.executar(new RegistrarProgressoComando(id, pedido.avaliacaoId()));
        return new ProgressoDto(MetaDto.de(resultado.meta()), resultado.alerta().orElse(null),
                consultarMetas.retirarSugestao(id).orElse(null));
    }
}
