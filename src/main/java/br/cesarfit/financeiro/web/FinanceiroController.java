package br.cesarfit.financeiro.web;

import br.cesarfit.financeiro.application.AlterarMensalidade;
import br.cesarfit.financeiro.application.AplicarCupom;
import br.cesarfit.financeiro.application.ConsultarFinanceiro;
import br.cesarfit.financeiro.application.GerarMensalidade;
import br.cesarfit.financeiro.application.GerarProximasMensalidades;
import br.cesarfit.financeiro.application.GerenciarCupons;
import br.cesarfit.financeiro.application.GerenciarDespesas;
import br.cesarfit.financeiro.application.MatriculasPort;
import br.cesarfit.financeiro.application.RegistrarPagamentoDeMensalidade;
import br.cesarfit.financeiro.application.TrocarPlanoDaCobranca;
import br.cesarfit.financeiro.domain.CategoriaDespesa;
import br.cesarfit.financeiro.domain.Cupom;
import br.cesarfit.financeiro.domain.Despesa;
import br.cesarfit.financeiro.domain.Dinheiro;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.PrevisaoDeSaldo;
import br.cesarfit.financeiro.domain.Repeticao;
import br.cesarfit.financeiro.infrastructure.agendamento.GeracaoAutomaticaDeMensalidades;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/financeiro")
public class FinanceiroController {

    /* ---------- pedidos ---------- */
    public record NovaMensalidade(Long matriculaId, String competencia, LocalDate vencimento) {
    }

    public record EdicaoDeMensalidade(LocalDate vencimento) {
    }

    public record TrocaDePlano(Long planoId) {
    }

    public record NovoPagamento(String valor, LocalDate data) {
    }

    public record CodigoDoCupom(String codigo) {
    }

    public record NovoCupom(String codigo, Integer percentual, LocalDate validade, Integer limiteDeUsos) {
    }

    public record AlteracaoDeCupom(Integer percentual, LocalDate validade, Integer limiteDeUsos) {
    }

    public record LancamentoDeRepeticao(String valor) {
    }

    public record RepeticaoDto(Long id, String descricao, String categoria, String categoriaNome, String fornecedor,
            boolean valorVariavel, String valor, String repeticao, LocalDate vencimento, boolean lancada,
            LocalDate lancadaEm, String valorLancado, String ultimoValor) {
    }

    public record DadosDespesa(String descricao, String valor, String categoria, LocalDate data, String fornecedor,
            String repetir, Integer meses, Boolean valorVariavel) {
    }

    /* ---------- respostas ---------- */
    public record PagamentoDto(LocalDate data, String valor, String abatidoDeEncargos, String abatidoDoPrincipal,
            String saldoApos) {
    }

    public record MensalidadeDto(Long id, Long alunoId, String aluno, String alunoCpf, Long matriculaId,
            String competencia,
            LocalDate vencimento, String valorOriginal, String cupom, String desconto, String situacao,
            long diasDeAtraso, String principal, String multa, String juros, String saldoDevedor,
            String totalPago, LocalDate quitadaEm, boolean podeAlterar, String plano, List<PagamentoDto> pagamentos) {
    }

    public record CupomDto(Long id, String codigo, int percentual, LocalDate validade, int limiteDeUsos, int usos,
            String situacao) {
    }

    public record DespesaDto(Long id, String descricao, String valor, String categoria, String categoriaNome,
            LocalDate data, String fornecedor, boolean podeAlterar, String repeticao) {
    }

    public record ResumoDto(String mes, String recebido, String despesas, Map<String, String> porCategoria,
            String resultado, String aReceberVencido) {
    }

    public record RecusaDto(Long matriculaId, String aluno, String motivo) {
    }

    public record LoteDto(LocalDate de, LocalDate ate, int geradas, int jaExistiam, int foraDaJanela,
            List<RecusaDto> recusadas, List<MensalidadeDto> mensalidades) {
    }

    public record ExecucaoDto(LocalDateTime quando, LoteDto resultado, String erro) {
    }

    public record GeracaoAutomaticaDto(boolean habilitada, String horario, int antecedenciaEmDias,
            LocalDate de, LocalDate ate, LocalDateTime proximaExecucao, ExecucaoDto ultimaExecucao) {
    }

    public record TrocaDto(LocalDate data, String de, String para, String valorNovo) {
    }

    public record PlanoCobradoDto(Long matriculaId, String plano, String valor) {
    }

    public record HistoricoDto(Long alunoId, String aluno, String cpf, List<PlanoCobradoDto> planos,
            List<TrocaDto> trocas, List<MensalidadeDto> mensalidades, String totalPago) {
    }

    public record SituacaoDto(Long alunoId, String aluno, String situacao, int mensalidadesVencidas,
            String saldoDevedor) {
    }

    private final GerarMensalidade gerarMensalidade;
    private final AlterarMensalidade alterarMensalidade;
    private final TrocarPlanoDaCobranca trocarPlanoDaCobranca;
    private final GerarProximasMensalidades gerarProximasMensalidades;
    private final GeracaoAutomaticaDeMensalidades geracaoAutomatica;
    private final RegistrarPagamentoDeMensalidade registrarPagamento;
    private final AplicarCupom aplicarCupom;
    private final GerenciarCupons cupons;
    private final GerenciarDespesas despesas;
    private final ConsultarFinanceiro consultas;

    public FinanceiroController(GerarMensalidade gerarMensalidade, AlterarMensalidade alterarMensalidade,
            TrocarPlanoDaCobranca trocarPlanoDaCobranca,
            GerarProximasMensalidades gerarProximasMensalidades,
            GeracaoAutomaticaDeMensalidades geracaoAutomatica, RegistrarPagamentoDeMensalidade registrarPagamento,
            AplicarCupom aplicarCupom, GerenciarCupons cupons, GerenciarDespesas despesas,
            ConsultarFinanceiro consultas) {
        this.gerarMensalidade = gerarMensalidade;
        this.alterarMensalidade = alterarMensalidade;
        this.trocarPlanoDaCobranca = trocarPlanoDaCobranca;
        this.gerarProximasMensalidades = gerarProximasMensalidades;
        this.geracaoAutomatica = geracaoAutomatica;
        this.registrarPagamento = registrarPagamento;
        this.aplicarCupom = aplicarCupom;
        this.cupons = cupons;
        this.despesas = despesas;
        this.consultas = consultas;
    }

    /* ---------- regularização de mensalidades ---------- */

    @GetMapping("/matriculas")
    public List<MatriculasPort.MatriculaInfo> matriculas() {
        return consultas.matriculasParaCobranca();
    }

    @GetMapping("/mensalidades")
    public List<MensalidadeDto> mensalidades() {
        return consultas.mensalidades().stream().map(this::dto).toList();
    }

    @GetMapping("/mensalidades/vencidas")
    public List<MensalidadeDto> vencidas() {
        return consultas.vencidas().stream().map(this::dto).toList();
    }

    @PostMapping("/mensalidades")
    public MensalidadeDto gerar(@RequestBody NovaMensalidade pedido) {
        return dto(gerarMensalidade.executar(pedido.matriculaId(), competencia(pedido.competencia()),
                pedido.vencimento()));
    }

    @PutMapping("/mensalidades/{id}")
    public MensalidadeDto alterar(@PathVariable Long id, @RequestBody EdicaoDeMensalidade pedido) {
        return dto(alterarMensalidade.executar(id, pedido.vencimento()));
    }

    @PostMapping("/matriculas/{matriculaId}/plano")
    public MatriculasPort.PlanoInfo trocarPlano(@PathVariable Long matriculaId, @RequestBody TrocaDePlano pedido) {
        return trocarPlanoDaCobranca.executar(matriculaId, pedido.planoId());
    }

    @GetMapping("/planos")
    public List<MatriculasPort.PlanoInfo> planos() {
        return consultas.planos();
    }

    @PostMapping("/mensalidades/proximas")
    public LoteDto gerarProximas() {
        return dto(gerarProximasMensalidades.executar());
    }

    @GetMapping("/mensalidades/geracao-automatica")
    public GeracaoAutomaticaDto geracaoAutomatica() {
        ExecucaoDto ultima = geracaoAutomatica.ultimaExecucao()
                .map(e -> new ExecucaoDto(e.quando(), e.resultado() == null ? null : dto(e.resultado()), e.erro()))
                .orElse(null);
        LocalDate hoje = consultas.hoje();
        int dias = geracaoAutomatica.antecedenciaEmDias();
        return new GeracaoAutomaticaDto(geracaoAutomatica.habilitada(), geracaoAutomatica.horario(), dias, hoje,
                hoje.plusDays(dias), geracaoAutomatica.habilitada() ? geracaoAutomatica.proximaExecucao() : null,
                ultima);
    }

    @PostMapping("/mensalidades/{id}/pagamentos")
    public MensalidadeDto pagar(@PathVariable Long id, @RequestBody NovoPagamento pedido) {
        return dto(registrarPagamento.executar(id, Dinheiro.de(pedido.valor()), pedido.data()).mensalidade());
    }

    @PostMapping("/mensalidades/{id}/cupom")
    public MensalidadeDto aplicarCupom(@PathVariable Long id, @RequestBody CodigoDoCupom pedido) {
        return dto(aplicarCupom.executar(id, pedido.codigo()));
    }

    @GetMapping("/alunos/{alunoId}/historico")
    public HistoricoDto historico(@PathVariable Long alunoId) {
        var h = consultas.historicoDoAluno(alunoId);
        return new HistoricoDto(h.alunoId(), h.aluno(), h.cpf(),
                h.planos().stream().map(p -> new PlanoCobradoDto(p.matriculaId(), p.plano(), p.valor().toString()))
                        .toList(),
                h.trocas().stream().map(t -> new TrocaDto(t.data(), t.de(), t.para(), t.valorNovo().toString()))
                        .toList(),
                h.mensalidades().stream().map(this::dto).toList(), h.totalPago().toString());
    }

    @GetMapping("/alunos/{alunoId}/situacao")
    public SituacaoDto situacao(@PathVariable Long alunoId) {
        var s = consultas.situacaoDoAluno(alunoId);
        return new SituacaoDto(s.alunoId(), s.aluno(), s.situacao(), s.mensalidadesVencidas(),
                s.saldoDevedor().toString());
    }

    /* ---------- cupons ---------- */

    @GetMapping("/cupons")
    public List<CupomDto> listarCupons() {
        return cupons.listar().stream().map(this::dto).toList();
    }

    @PostMapping("/cupons")
    public CupomDto criarCupom(@RequestBody NovoCupom pedido) {
        return dto(cupons.criar(pedido.codigo(), pedido.percentual(), pedido.validade(), pedido.limiteDeUsos()));
    }

    @PutMapping("/cupons/{id}")
    public CupomDto alterarCupom(@PathVariable Long id, @RequestBody AlteracaoDeCupom pedido) {
        return dto(cupons.alterar(id, pedido.percentual(), pedido.validade(), pedido.limiteDeUsos()));
    }

    @DeleteMapping("/cupons/{id}")
    public void excluirCupom(@PathVariable Long id) {
        cupons.excluir(id);
    }

    @PostMapping("/cupons/{id}/desativacao")
    public CupomDto desativarCupom(@PathVariable Long id) {
        return dto(cupons.desativar(id));
    }

    /* ---------- despesas ---------- */

    @GetMapping("/despesas")
    public List<DespesaDto> listarDespesas(@RequestParam(required = false) String mes) {
        YearMonth filtro = mes == null || mes.isBlank() ? null : competencia(mes);
        return despesas.doMes(filtro).stream().map(this::dto).toList();
    }

    @PostMapping("/despesas")
    public DespesaDto registrarDespesa(@RequestBody DadosDespesa d) {
        return dto(despesas.registrar(d.descricao(), Dinheiro.de(d.valor()), d.categoria(), d.data(), d.fornecedor(),
                repeticao(d)));
    }

    @GetMapping("/despesas/repeticoes")
    public List<RepeticaoDto> repeticoes() {
        return despesas.repeticoesDoMes().stream().map(x -> {
            var r = x.recorrente();
            return new RepeticaoDto(r.id(), r.descricao(), r.categoria().name(), r.categoria().nome(), r.fornecedor(),
                    r.valorVariavel(), r.valor() == null ? null : r.valor().toString(), x.repeticao(), x.vencimento(),
                    x.lancada().isPresent(), x.lancada().map(Despesa::data).orElse(null),
                    x.lancada().map(d -> d.valor().toString()).orElse(null),
                    x.ultimoValor() == null ? null : x.ultimoValor().toString());
        }).toList();
    }

    @PostMapping("/despesas/repeticoes/{id}/lancamento")
    public DespesaDto lancarRepeticao(@PathVariable Long id, @RequestBody(required = false) LancamentoDeRepeticao p) {
        Dinheiro valor = p == null || p.valor() == null || p.valor().isBlank() ? null : Dinheiro.de(p.valor());
        return dto(despesas.lancarRepeticao(id, valor));
    }

    @PostMapping("/despesas/repeticoes/{id}/encerramento")
    public void encerrarRepeticao(@PathVariable Long id) {
        despesas.encerrarRepeticao(id);
    }

    @PutMapping("/despesas/{id}")
    public DespesaDto alterarDespesa(@PathVariable Long id, @RequestBody DadosDespesa d) {
        return dto(despesas.alterar(id, d.descricao(), Dinheiro.de(d.valor()), d.categoria(), d.data(),
                d.fornecedor()));
    }

    @DeleteMapping("/despesas/{id}")
    public void excluirDespesa(@PathVariable Long id) {
        despesas.excluir(id);
    }

    @GetMapping("/categorias")
    public Map<String, String> categorias() {
        Map<String, String> mapa = new LinkedHashMap<>();
        Arrays.stream(CategoriaDespesa.values()).forEach(c -> mapa.put(c.name(), c.nome()));
        return mapa;
    }

    @GetMapping("/resumo")
    public ResumoDto resumo(@RequestParam(required = false) String mes) {
        YearMonth alvo = mes == null || mes.isBlank() ? YearMonth.from(consultas.hoje()) : competencia(mes);
        var r = consultas.resumo(alvo);
        Map<String, String> porCategoria = new LinkedHashMap<>();
        r.despesasPorCategoria().forEach((c, v) -> porCategoria.put(c.nome(), v.toString()));
        return new ResumoDto(alvo.toString(), r.recebido().toString(), r.despesas().toString(), porCategoria,
                r.resultado().toString(), r.aReceberVencido().toString());
    }

    /* ---------- conversões ---------- */

    private static YearMonth competencia(String texto) {
        try {
            return YearMonth.parse(texto);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ErroFinanceiro("Informe a competência no formato AAAA-MM");
        }
    }

    private MensalidadeDto dto(Mensalidade m) {
        PrevisaoDeSaldo p = consultas.previsao(m);
        List<PagamentoDto> pagamentos = m.pagamentos().stream().map(x -> new PagamentoDto(x.data(),
                x.valor().toString(), x.abatidoDeEncargos().toString(), x.abatidoDoPrincipal().toString(),
                x.saldoApos().toString())).toList();
        return new MensalidadeDto(m.id(), m.alunoId(), consultas.nomeDoAluno(m.alunoId()),
                consultas.cpfDoAluno(m.alunoId()), m.matriculaId(),
                m.competencia().toString(), m.vencimento(), m.valorOriginal().toString(), m.cupom(),
                m.desconto().toString(), m.situacao(consultas.hoje()).name(), p.diasDeAtraso(),
                p.principal().toString(), p.multa().toString(), p.juros().toString(), p.total().toString(),
                m.totalPago().toString(), m.quitadaEm(), m.podeSerAlterada(consultas.hoje()), m.plano(),
                pagamentos);
    }

    private CupomDto dto(Cupom c) {
        return new CupomDto(c.id(), c.codigo(), c.percentual(), c.validade(), c.limiteDeUsos(), c.usos(),
                c.situacao(cupons.hoje()).name());
    }

    private DespesaDto dto(Despesa d) {
        boolean podeAlterar = YearMonth.from(d.data()).equals(YearMonth.from(consultas.hoje()));
        return new DespesaDto(d.id(), d.descricao(), d.valor().toString(), d.categoria().name(),
                d.categoria().nome(), d.data(), d.fornecedor(), podeAlterar, despesas.repeticaoDe(d));
    }

    private static Repeticao repeticao(DadosDespesa d) {
        if (d.repetir() == null || d.repetir().isBlank()) return Repeticao.NENHUMA;
        Repeticao.Tipo tipo;
        try {
            tipo = Repeticao.Tipo.valueOf(d.repetir());
        } catch (IllegalArgumentException e) {
            throw new ErroFinanceiro("Opção de repetição inválida");
        }
        return new Repeticao(tipo, d.meses(), Boolean.TRUE.equals(d.valorVariavel()));
    }

    private LoteDto dto(GerarProximasMensalidades.Resultado r) {
        return new LoteDto(r.de(), r.ate(), r.geradas().size(), r.jaExistiam(), r.foraDaJanela(),
                r.recusadas().stream().map(x -> new RecusaDto(x.matriculaId(), x.aluno(), x.motivo())).toList(),
                r.geradas().stream().map(this::dto).toList());
    }
}
