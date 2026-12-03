package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.domain.CategoriaDespesa;
import br.cesarfit.financeiro.domain.Despesa;
import br.cesarfit.financeiro.domain.DespesaRepository;
import br.cesarfit.financeiro.domain.Dinheiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import br.cesarfit.financeiro.domain.PlanoDeCobranca;
import br.cesarfit.financeiro.domain.PlanoDeCobrancaRepository;
import br.cesarfit.financeiro.domain.TrocaDePlano;
import br.cesarfit.financeiro.domain.PoliticaDeEncargos;
import br.cesarfit.financeiro.domain.PrevisaoDeSaldo;
import br.cesarfit.financeiro.domain.SituacaoMensalidade;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Consultas do financeiro: mensalidades com saldo atualizado, inadimplência e resumo do mês. */
public class ConsultarFinanceiro {
    public record SituacaoDoAluno(Long alunoId, String aluno, String situacao, int mensalidadesVencidas,
            Dinheiro saldoDevedor) {
    }

    public record ResumoDoMes(YearMonth mes, Dinheiro recebido, Dinheiro despesas,
            Map<CategoriaDespesa, Dinheiro> despesasPorCategoria, Dinheiro resultado, Dinheiro aReceberVencido) {
    }

    public record TrocaInfo(LocalDate data, String de, String para, Dinheiro valorNovo) {
    }

    public record PlanoCobrado(Long matriculaId, String plano, Dinheiro valor, String situacaoDaMatricula) {
    }

    public record HistoricoDoAluno(Long alunoId, String aluno, String cpf, List<PlanoCobrado> planos,
            List<TrocaInfo> trocas, List<Mensalidade> mensalidades, Dinheiro totalPago) {
    }

    private final MensalidadeRepository mensalidades;
    private final DespesaRepository despesas;
    private final MatriculasPort matriculas;
    private final PlanoDeCobrancaRepository planosDeCobranca;
    private final PoliticaDeEncargos politica;
    private final Clock relogio;

    public ConsultarFinanceiro(MensalidadeRepository mensalidades, DespesaRepository despesas,
            MatriculasPort matriculas, PlanoDeCobrancaRepository planosDeCobranca, PoliticaDeEncargos politica,
            Clock relogio) {
        this.planosDeCobranca = planosDeCobranca;
        this.mensalidades = mensalidades;
        this.despesas = despesas;
        this.matriculas = matriculas;
        this.politica = politica;
        this.relogio = relogio;
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }

    public PrevisaoDeSaldo previsao(Mensalidade mensalidade) {
        return mensalidade.previsao(hoje(), politica);
    }

    /** Plano cobrado hoje, trocas de plano, mensalidades e pagamentos de um aluno. */
    public HistoricoDoAluno historicoDoAluno(Long alunoId) {
        List<PlanoCobrado> planos = new ArrayList<>();
        List<TrocaInfo> trocas = new ArrayList<>();
        for (MatriculasPort.MatriculaInfo m : matriculas.matriculas()) {
            if (!alunoId.equals(m.alunoId())) continue;
            MatriculasPort.MatriculaInfo efetiva = TrocarPlanoDaCobranca.comPlanoDeCobranca(m, planosDeCobranca,
                    matriculas);
            if ("ATIVA".equals(m.situacao())) {
                planos.add(new PlanoCobrado(m.matriculaId(), efetiva.plano(), Dinheiro.de(efetiva.valorDoPlano()),
                        m.situacao()));
            }
            planosDeCobranca.daMatricula(m.matriculaId()).ifPresent(p -> trocas.addAll(trocasDe(p, m)));
        }
        java.util.Collections.reverse(trocas);
        trocas.sort(Comparator.comparing(TrocaInfo::data).reversed());
        List<Mensalidade> doAluno = mensalidades.doAluno(alunoId).stream()
                .sorted(Comparator.comparing(Mensalidade::competencia).reversed()).toList();
        Dinheiro total = doAluno.stream().map(Mensalidade::totalPago).reduce(Dinheiro.ZERO, Dinheiro::mais);
        return new HistoricoDoAluno(alunoId, matriculas.nomeDoAluno(alunoId), matriculas.cpfDoAluno(alunoId),
                planos, trocas, doAluno, total);
    }

    private List<TrocaInfo> trocasDe(PlanoDeCobranca p, MatriculasPort.MatriculaInfo m) {
        List<TrocaDePlano> registradas = p.trocas();
        if (registradas.isEmpty() && p.alteradoEm() != null) {
            // troca feita antes de existir o histórico: o plano anterior não foi guardado
            registradas = List.of(new TrocaDePlano(p.alteradoEm(), null, p.planoId()));
        }
        return registradas.stream().map(t -> {
            var de = matriculas.plano(t.planoAnteriorId());
            var para = matriculas.plano(t.planoNovoId());
            return new TrocaInfo(t.data(), de.map(MatriculasPort.PlanoInfo::nome).orElse("plano anterior não registrado"),
                    para.map(MatriculasPort.PlanoInfo::nome).orElse("-"),
                    para.map(x -> Dinheiro.de(x.valor())).orElse(Dinheiro.ZERO));
        }).toList();
    }

    public String cpfDoAluno(Long alunoId) {
        return matriculas.cpfDoAluno(alunoId);
    }

    public String nomeDoAluno(Long alunoId) {
        return matriculas.nomeDoAluno(alunoId);
    }

    public List<Mensalidade> mensalidades() {
        return mensalidades.todas().stream()
                .sorted(Comparator.comparing(Mensalidade::vencimento).reversed()).toList();
    }

    /** Identifica as mensalidades vencidas e não quitadas, da mais atrasada para a mais recente. */
    public List<Mensalidade> vencidas() {
        LocalDate hoje = hoje();
        return mensalidades.todas().stream().filter(m -> m.vencidaEm(hoje))
                .sorted(Comparator.comparing(Mensalidade::vencimento)).toList();
    }

    /** EM_DIA, INADIMPLENTE (tem mensalidade vencida em aberto) ou SEM_MENSALIDADES. */
    public SituacaoDoAluno situacaoDoAluno(Long alunoId) {
        LocalDate hoje = hoje();
        List<Mensalidade> doAluno = mensalidades.doAluno(alunoId);
        List<Mensalidade> vencidas = doAluno.stream().filter(m -> m.vencidaEm(hoje)).toList();
        Dinheiro saldo = doAluno.stream().map(m -> m.previsao(hoje, politica).total())
                .reduce(Dinheiro.ZERO, Dinheiro::mais);
        String situacao = doAluno.isEmpty() ? "SEM_MENSALIDADES" : vencidas.isEmpty() ? "EM_DIA" : "INADIMPLENTE";
        return new SituacaoDoAluno(alunoId, matriculas.nomeDoAluno(alunoId), situacao, vencidas.size(), saldo);
    }

    /** Resultado do mês: recebido (pagamentos com data no mês) menos despesas do mês. */
    public ResumoDoMes resumo(YearMonth mes) {
        LocalDate hoje = hoje();
        Dinheiro recebido = mensalidades.todas().stream().flatMap(m -> m.pagamentos().stream())
                .filter(p -> YearMonth.from(p.data()).equals(mes))
                .map(p -> p.valor()).reduce(Dinheiro.ZERO, Dinheiro::mais);
        Map<CategoriaDespesa, Dinheiro> porCategoria = new EnumMap<>(CategoriaDespesa.class);
        Dinheiro totalDespesas = Dinheiro.ZERO;
        for (Despesa d : despesas.todas()) {
            if (!YearMonth.from(d.data()).equals(mes)) continue;
            porCategoria.merge(d.categoria(), d.valor(), Dinheiro::mais);
            totalDespesas = totalDespesas.mais(d.valor());
        }
        Dinheiro vencido = mensalidades.todas().stream().filter(m -> m.situacao(hoje) != SituacaoMensalidade.QUITADA
                && m.vencidaEm(hoje)).map(m -> m.previsao(hoje, politica).total()).reduce(Dinheiro.ZERO, Dinheiro::mais);
        return new ResumoDoMes(mes, recebido, totalDespesas, porCategoria, recebido.menos(totalDespesas), vencido);
    }

    public List<MatriculasPort.PlanoInfo> planos() {
        return matriculas.planos();
    }

    public List<MatriculasPort.MatriculaInfo> matriculasParaCobranca() {
        return matriculas.matriculas().stream().filter(m -> "ATIVA".equals(m.situacao()))
                .map(m -> TrocarPlanoDaCobranca.comPlanoDeCobranca(m, planosDeCobranca, matriculas)).toList();
    }
}
