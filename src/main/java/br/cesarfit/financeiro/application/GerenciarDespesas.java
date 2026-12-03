package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.domain.CategoriaDespesa;
import br.cesarfit.financeiro.domain.Despesa;
import br.cesarfit.financeiro.domain.DespesaRecorrente;
import br.cesarfit.financeiro.domain.DespesaRecorrenteRepository;
import br.cesarfit.financeiro.domain.DespesaRepository;
import br.cesarfit.financeiro.domain.Repeticao;
import br.cesarfit.financeiro.domain.Dinheiro;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Registro de despesas: registrar (podendo repetir todo mês ou por X meses), alterar, excluir
 * (só na competência aberta), listar por mês e lançar as despesas que se repetem.
 */
public class GerenciarDespesas {
    private final TransacaoFinanceira transacao;
    private final DespesaRepository despesas;
    private final DespesaRecorrenteRepository recorrentes;
    private final Clock relogio;

    public GerenciarDespesas(TransacaoFinanceira transacao, DespesaRepository despesas,
            DespesaRecorrenteRepository recorrentes, Clock relogio) {
        this.transacao = transacao;
        this.despesas = despesas;
        this.recorrentes = recorrentes;
        this.relogio = relogio;
    }

    /** Uma despesa que se repete e como ela está no mês atual. */
    public record SituacaoDaRepeticao(DespesaRecorrente recorrente, String repeticao, LocalDate vencimento,
            Optional<Despesa> lancada, Dinheiro ultimoValor) {
    }

    public Despesa registrar(String descricao, Dinheiro valor, String categoria, LocalDate data, String fornecedor) {
        return registrar(descricao, valor, categoria, data, fornecedor, Repeticao.NENHUMA);
    }

    /** Registra a despesa; se ela se repete, cria a repetição a partir dela (este é o primeiro lançamento). */
    public Despesa registrar(String descricao, Dinheiro valor, String categoria, LocalDate data, String fornecedor,
            Repeticao repeticao) {
        return transacao.executar(() -> {
            exigirSemDuplicidade(null, descricao, valor, data);
            LocalDate hoje = LocalDate.now(relogio);
            CategoriaDespesa cat = CategoriaDespesa.de(categoria);
            Despesa nova = Despesa.registrar(descricao, valor, cat, data, fornecedor, hoje);
            if (repeticao != null && repeticao.repete()) {
                DespesaRecorrente recorrente = recorrentes.salvar(DespesaRecorrente.aPartirDe(nova, repeticao));
                nova = Despesa.registrar(descricao, valor, cat, data, fornecedor, hoje, recorrente.id());
            }
            return despesas.salvar(nova);
        });
    }

    /** As repetições que valem neste mês: já lançadas ou a lançar. */
    public List<SituacaoDaRepeticao> repeticoesDoMes() {
        YearMonth atual = YearMonth.from(LocalDate.now(relogio));
        List<Despesa> todas = despesas.todas();
        return recorrentes.todas().stream().filter(r -> r.valeEm(atual))
                .sorted(Comparator.comparing(DespesaRecorrente::dia))
                .map(r -> {
                    Optional<Despesa> lancada = todas.stream()
                            .filter(d -> r.id().equals(d.recorrenciaId()) && YearMonth.from(d.data()).equals(atual))
                            .findFirst();
                    Dinheiro ultimo = todas.stream().filter(d -> r.id().equals(d.recorrenciaId()))
                            .max(Comparator.comparing(Despesa::data)).map(Despesa::valor).orElse(r.valor());
                    return new SituacaoDaRepeticao(r, r.descricaoDaRepeticao(atual), r.vencimentoEm(atual), lancada,
                            ultimo);
                }).toList();
    }

    /** Lança neste mês uma despesa que se repete; valor variável exige o valor da conta. */
    public Despesa lancarRepeticao(Long recorrenteId, Dinheiro valorInformado) {
        LocalDate hoje = LocalDate.now(relogio);
        YearMonth atual = YearMonth.from(hoje);
        SituacaoDaRepeticao situacao = repeticoesDoMes().stream()
                .filter(s -> s.recorrente().id().equals(recorrenteId)).findFirst()
                .orElseThrow(() -> new ErroFinanceiro("Esta despesa não se repete neste mês"));
        DespesaRecorrente r = situacao.recorrente();
        if (situacao.lancada().isPresent()) {
            throw new ErroFinanceiro("A despesa " + r.descricao() + " já foi lançada neste mês");
        }
        Dinheiro valor = r.valorVariavel() ? valorInformado : r.valor();
        if (r.valorVariavel() && valor == null) {
            throw new ErroFinanceiro("Informe o valor da conta de " + r.descricao());
        }
        LocalDate data = r.dataDoLancamento(atual, hoje);
        return transacao.executar(() -> {
            exigirSemDuplicidade(null, r.descricao(), valor, data);
            return despesas.salvar(Despesa.registrar(r.descricao(), valor, r.categoria(), data, r.fornecedor(), hoje,
                    r.id()));
        });
    }

    /** Rotina diária: lança as repetições de valor fixo cujo dia já chegou e que ainda não foram lançadas. */
    public List<Despesa> lancarFixasDoDia() {
        LocalDate hoje = LocalDate.now(relogio);
        return repeticoesDoMes().stream()
                .filter(s -> !s.recorrente().valorVariavel() && s.lancada().isEmpty() && !s.vencimento().isAfter(hoje))
                .map(s -> lancarRepeticao(s.recorrente().id(), null)).toList();
    }

    public DespesaRecorrente encerrarRepeticao(Long recorrenteId) {
        return transacao.executar(() -> {
            DespesaRecorrente r = recorrentes.porId(recorrenteId)
                    .orElseThrow(() -> new ErroFinanceiro("Repetição não encontrada"));
            r.encerrar();
            return recorrentes.salvar(r);
        });
    }

    /** "Todo mês" ou "Parcela 3 de 10", para mostrar ao lado da despesa lançada. */
    public String repeticaoDe(Despesa d) {
        if (d.recorrenciaId() == null) return null;
        return recorrentes.porId(d.recorrenciaId()).map(r -> r.descricaoDaRepeticao(YearMonth.from(d.data())))
                .orElse(null);
    }

    public Despesa alterar(Long id, String descricao, Dinheiro valor, String categoria, LocalDate data,
            String fornecedor) {
        return transacao.executar(() -> {
            Despesa despesa = buscar(id);
            exigirSemDuplicidade(id, descricao, valor, data);
            despesa.alterar(descricao, valor, CategoriaDespesa.de(categoria), data, fornecedor, LocalDate.now(relogio));
            return despesas.salvar(despesa);
        });
    }

    public void excluir(Long id) {
        transacao.executar(() -> {
            Despesa despesa = buscar(id);
            despesa.exigirCompetenciaAberta(LocalDate.now(relogio));
            despesas.excluir(id);
            return null;
        });
    }

    public List<Despesa> doMes(YearMonth mes) {
        return despesas.todas().stream()
                .filter(d -> mes == null || YearMonth.from(d.data()).equals(mes))
                .sorted(Comparator.comparing(Despesa::data).reversed())
                .toList();
    }

    private void exigirSemDuplicidade(Long ignorar, String descricao, Dinheiro valor, LocalDate data) {
        if (valor == null || data == null) return;
        boolean duplicada = despesas.todas().stream()
                .anyMatch(d -> !Objects.equals(d.id(), ignorar) && d.mesmaDe(descricao, valor, data));
        if (duplicada) {
            throw new ErroFinanceiro("Já existe uma despesa com a mesma descrição, valor e data (lançamento duplicado)");
        }
    }

    private Despesa buscar(Long id) {
        return despesas.porId(id).orElseThrow(() -> new ErroFinanceiro("Despesa não encontrada"));
    }
}
