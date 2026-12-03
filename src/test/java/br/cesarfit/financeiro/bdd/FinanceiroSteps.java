package br.cesarfit.financeiro.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.cesarfit.Operacoes;
import br.cesarfit.financeiro.application.AlterarMensalidade;
import br.cesarfit.financeiro.application.AplicarCupom;
import br.cesarfit.financeiro.application.ConsultarFinanceiro;
import br.cesarfit.financeiro.application.GerarMensalidade;
import br.cesarfit.financeiro.application.GerenciarCupons;
import br.cesarfit.financeiro.application.GerenciarDespesas;
import br.cesarfit.financeiro.application.RegistrarPagamentoDeMensalidade;
import br.cesarfit.financeiro.application.TrocarPlanoDaCobranca;
import br.cesarfit.financeiro.domain.Cupom;
import br.cesarfit.financeiro.domain.Despesa;
import br.cesarfit.financeiro.domain.Dinheiro;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.PagamentoMensalidade;
import br.cesarfit.financeiro.domain.Repeticao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Autowired;

public class FinanceiroSteps {
    private static final AtomicInteger SEQUENCIA_CPF = new AtomicInteger(100000000);

    @Autowired private Operacoes matriculas;
    @Autowired private GerarMensalidade gerarMensalidade;
    @Autowired private RegistrarPagamentoDeMensalidade registrarPagamento;
    @Autowired private AplicarCupom aplicarCupom;
    @Autowired private AlterarMensalidade alterarMensalidade;
    @Autowired private TrocarPlanoDaCobranca trocarPlanoDaCobranca;
    @Autowired private GerenciarCupons cupons;
    @Autowired private GerenciarDespesas despesas;
    @Autowired private ConsultarFinanceiro consultas;

    private Long alunoId;
    private Long matriculaId;
    private Mensalidade mensalidade;
    private PagamentoMensalidade ultimoPagamento;
    private Despesa despesa;
    private RuntimeException erro;
    private final Map<String, Long> planos = new HashMap<>();

    @Before
    public void limparEstado() {
        alunoId = null;
        matriculaId = null;
        mensalidade = null;
        ultimoPagamento = null;
        despesa = null;
        erro = null;
        planos.clear();
    }

    private void capturar(Runnable acao) {
        try {
            acao.run();
        } catch (ErroFinanceiro | IllegalArgumentException e) {
            erro = e;
        }
    }

    private LocalDate hoje() {
        return consultas.hoje();
    }

    /** CPF válido e diferente a cada aluno do cenário. */
    private static String novoCpf() {
        String base = String.valueOf(SEQUENCIA_CPF.incrementAndGet());
        int[] d = new int[11];
        for (int i = 0; i < 9; i++) d[i] = base.charAt(i) - '0';
        for (int n = 9; n <= 10; n++) {
            int soma = 0;
            for (int j = 0; j < n; j++) soma += d[j] * (n + 1 - j);
            int digito = 11 - soma % 11;
            d[n] = digito >= 10 ? 0 : digito;
        }
        StringBuilder cpf = new StringBuilder();
        for (int x : d) cpf.append(x);
        return cpf.toString();
    }

    private Mensalidade recarregar() {
        assertNotNull(mensalidade, "Nenhuma mensalidade no cenário");
        return consultas.mensalidades().stream().filter(m -> m.id().equals(mensalidade.id())).findFirst()
                .orElseThrow();
    }

    /* ---------- matrícula e mensalidade ---------- */

    @Dado("que o aluno {string} está matriculado no plano {string} de R$ {int},{int}")
    public void alunoMatriculado(String nome, String plano, int reais, int centavos) {
        Long planoId = matriculas.salvar("plano", plano, reais + centavos / 100.0, null, "",
                Map.of("duracao", "30")).id;
        Map<String, String> campos = new HashMap<>(Map.of("cpf", novoCpf(), "email", nome.toLowerCase() + "@cesarfit.com",
                "telefone", "81999990000", "nascimento", "1998-04-12", "situacao", "ATIVO"));
        var cadastro = matriculas.cadastrarAluno(null, nome, campos, planoId);
        alunoId = cadastro.aluno().id;
        List<br.cesarfit.Registro> historico = cadastro.matriculas();
        matriculaId = historico.get(historico.size() - 1).id;
    }

    @Dado("que a matrícula do aluno foi cancelada")
    public void matriculaCancelada() {
        matriculas.salvar("cancelarMatricula", "Cancelamento", 0, matriculaId, "", Map.of());
    }

    private void gerar(LocalDate vencimento) {
        mensalidade = gerarMensalidade.executar(matriculaId, YearMonth.from(vencimento), vencimento);
    }

    @Dado("que foi gerada a mensalidade com vencimento há {int} dias")
    public void mensalidadeVencida(int dias) {
        gerar(hoje().minusDays(dias));
    }

    @Dado("que foi gerada a mensalidade com vencimento daqui a {int} dias")
    public void mensalidadeNoPrazo(int dias) {
        gerar(hoje().plusDays(dias));
    }

    @Quando("eu tento gerar a mensalidade com vencimento hoje")
    public void tentarGerarHoje() {
        capturar(() -> gerar(hoje()));
    }

    @Quando("eu tento gerar outra mensalidade para a mesma competência")
    public void tentarGerarDeNovo() {
        capturar(() -> gerar(mensalidade.vencimento()));
    }

    /* ---------- edição ---------- */

    @Dado("que foi gerada outra mensalidade no próximo mês")
    public void outraNoProximoMes() {
        gerar(YearMonth.from(hoje()).plusMonths(1).atDay(10));
    }

    @Dado("que foi gerada a mensalidade com vencimento no último dia do mês")
    public void mensalidadeNoUltimoDia() {
        gerar(YearMonth.from(hoje()).atEndOfMonth());
    }

    @Dado("que existe o plano {string} de R$ {int},{int}")
    public void existePlano(String nome, int reais, int centavos) {
        planos.put(nome, matriculas.salvar("plano", nome, reais + centavos / 100.0, null, "",
                Map.of("duracao", "30")).id);
    }

    @Quando("eu altero o vencimento da mensalidade para hoje")
    public void alterarVencimentoParaHoje() {
        mensalidade = alterarMensalidade.executar(mensalidade.id(), hoje());
    }

    @Quando("eu tento alterar o vencimento da mensalidade para hoje")
    public void tentarAlterarVencimentoParaHoje() {
        capturar(this::alterarVencimentoParaHoje);
    }

    @Quando("eu tento alterar o vencimento da mensalidade para o mês seguinte")
    public void tentarAlterarParaMesSeguinte() {
        capturar(() -> alterarMensalidade.executar(mensalidade.id(), mensalidade.vencimento().plusMonths(1)));
    }

    @Quando("eu troco a mensalidade para o plano {string}")
    public void trocarPlano(String plano) {
        trocarPlanoDaCobranca.executar(matriculaId, planos.get(plano));
    }

    @Quando("eu tento trocar a mensalidade para o plano {string}")
    public void tentarTrocarPlano(String plano) {
        capturar(() -> trocarPlano(plano));
    }

    @Entao("o histórico do aluno deve ter {int} troca(s) de plano, a última para {string}")
    public void historicoDeTrocas(int quantidade, String plano) {
        var historico = consultas.historicoDoAluno(alunoId);
        assertEquals(quantidade, historico.trocas().size());
        assertEquals(plano, historico.trocas().get(0).para());
    }

    @Entao("a mensalidade deve ter sido gerada no plano {string}")
    public void planoDaMensalidade(String plano) {
        assertEquals(plano, recarregar().plano());
    }

    @Entao("o vencimento da mensalidade deve ser hoje")
    public void vencimentoHoje() {
        assertEquals(hoje(), recarregar().vencimento());
    }

    /* ---------- pagamentos ---------- */

    @Quando("eu registro um pagamento de {string}")
    public void pagar(String valor) {
        var resultado = registrarPagamento.executar(mensalidade.id(), Dinheiro.de(valor), null);
        mensalidade = resultado.mensalidade();
        ultimoPagamento = resultado.pagamento();
    }

    @Quando("eu tento registrar um pagamento de {string}")
    public void tentarPagar(String valor) {
        capturar(() -> pagar(valor));
    }

    @Quando("eu tento registrar um pagamento de {string} com data daqui a {int} dia")
    public void tentarPagarNoFuturo(String valor, int dias) {
        capturar(() -> registrarPagamento.executar(mensalidade.id(), Dinheiro.de(valor), hoje().plusDays(dias)));
    }

    @Entao("o saldo devedor da mensalidade deve ser {string}")
    public void saldo(String valor) {
        assertEquals(valor, consultas.previsao(recarregar()).total().toString());
    }

    @Entao("a multa deve ser {string}")
    public void multa(String valor) {
        assertEquals(valor, consultas.previsao(recarregar()).multa().toString());
    }

    @Entao("os juros devem ser {string}")
    public void juros(String valor) {
        assertEquals(valor, consultas.previsao(recarregar()).juros().toString());
    }

    @Entao("a situação da mensalidade deve ser {string}")
    public void situacaoDaMensalidade(String situacao) {
        assertEquals(situacao, recarregar().situacao(hoje()).name());
    }

    @Entao("a mensalidade deve aparecer na lista de vencidas")
    public void naListaDeVencidas() {
        assertTrue(consultas.vencidas().stream().anyMatch(m -> m.id().equals(mensalidade.id())));
    }

    @Entao("a mensalidade não deve mais aparecer na lista de vencidas")
    public void foraDaListaDeVencidas() {
        assertFalse(consultas.vencidas().stream().anyMatch(m -> m.id().equals(mensalidade.id())));
    }

    @Entao("a situação do aluno deve ser {string}")
    public void situacaoDoAluno(String situacao) {
        assertEquals(situacao, consultas.situacaoDoAluno(alunoId).situacao());
    }

    @Entao("o último pagamento deve abater {string} de encargos e {string} do principal")
    public void abatimento(String encargos, String principal) {
        assertEquals(encargos, ultimoPagamento.abatidoDeEncargos().toString());
        assertEquals(principal, ultimoPagamento.abatidoDoPrincipal().toString());
    }

    /* ---------- cupons ---------- */

    private Cupom criarCupom(String codigo, int percentual, LocalDate validade, int limite) {
        return cupons.criar(codigo, percentual, validade, limite);
    }

    @Quando("eu cadastro o cupom {string} de {int}% válido por {int} dias com limite de {int} usos")
    @Dado("que existe o cupom {string} de {int}% válido por {int} dias com limite de {int} usos")
    public void cadastrarCupom(String codigo, int percentual, int dias, int limite) {
        criarCupom(codigo, percentual, hoje().plusDays(dias), limite);
    }

    @Quando("eu tento cadastrar o cupom {string} de {int}% válido por {int} dias com limite de {int} usos")
    public void tentarCadastrarCupom(String codigo, int percentual, int dias, int limite) {
        capturar(() -> cadastrarCupom(codigo, percentual, dias, limite));
    }

    @Quando("eu tento cadastrar o cupom {string} de {int}% válido até ontem com limite de {int} usos")
    public void tentarCadastrarCupomVencido(String codigo, int percentual, int limite) {
        capturar(() -> criarCupom(codigo, percentual, hoje().minusDays(1), limite));
    }

    @Dado("que o cupom {string} foi desativado")
    public void desativar(String codigo) {
        Long id = cupons.listar().stream().filter(c -> c.codigo().equals(codigo)).findFirst().orElseThrow().id();
        cupons.desativar(id);
    }

    private Cupom cupom(String codigo) {
        return cupons.listar().stream().filter(c -> c.codigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new AssertionError("Cupom não cadastrado: " + codigo));
    }

    @Entao("o cupom {string} deve estar {string}")
    public void situacaoDoCupom(String codigo, String situacao) {
        assertEquals(situacao, cupom(codigo).situacao(hoje()).name());
    }

    @Entao("o cupom {string} deve ter {int} uso")
    public void usosDoCupom(String codigo, int usos) {
        assertEquals(usos, cupom(codigo).usos());
    }

    @Quando("eu aplico o cupom {string} na mensalidade")
    public void aplicar(String codigo) {
        mensalidade = aplicarCupom.executar(mensalidade.id(), codigo);
    }

    @Quando("eu tento aplicar o cupom {string} na mensalidade")
    public void tentarAplicar(String codigo) {
        capturar(() -> aplicar(codigo));
    }

    @Quando("eu altero o cupom {string} para {int}% com limite de {int} usos")
    public void alterarCupom(String codigo, int percentual, int limite) {
        cupons.alterar(cupom(codigo).id(), percentual, hoje().plusDays(30), limite);
    }

    @Quando("eu tento alterar o cupom {string} para {int}% com limite de {int} usos")
    public void tentarAlterarCupom(String codigo, int percentual, int limite) {
        capturar(() -> alterarCupom(codigo, percentual, limite));
    }

    @Quando("eu excluo o cupom {string}")
    public void excluirCupom(String codigo) {
        cupons.excluir(cupom(codigo).id());
    }

    @Quando("eu tento excluir o cupom {string}")
    public void tentarExcluirCupom(String codigo) {
        capturar(() -> excluirCupom(codigo));
    }

    @Entao("o cupom {string} deve ter desconto de {int}% e limite de {int} usos")
    public void cupomAlterado(String codigo, int percentual, int limite) {
        assertEquals(percentual, cupom(codigo).percentual());
        assertEquals(limite, cupom(codigo).limiteDeUsos());
    }

    @Entao("o cupom {string} não deve mais existir")
    public void cupomExcluido(String codigo) {
        assertTrue(cupons.listar().stream().noneMatch(c -> c.codigo().equals(codigo)));
    }

    /* ---------- despesas ---------- */

    private void registrarDespesa(String descricao, String valor, String categoria, LocalDate data) {
        despesa = despesas.registrar(descricao, Dinheiro.de(valor), categoria, data, null);
    }

    @Quando("eu registro a despesa {string} de {string} na categoria {string} com data de hoje")
    @Dado("que eu registro a despesa {string} de {string} na categoria {string} com data de hoje")
    public void despesaHoje(String descricao, String valor, String categoria) {
        registrarDespesa(descricao, valor, categoria, hoje());
    }

    @Quando("eu tento registrar a despesa {string} de {string} na categoria {string} com data de hoje")
    public void tentarDespesaHoje(String descricao, String valor, String categoria) {
        capturar(() -> despesaHoje(descricao, valor, categoria));
    }

    @Quando("eu tento registrar a despesa {string} de {string} na categoria {string} com data daqui a {int} dias")
    public void tentarDespesaFutura(String descricao, String valor, String categoria, int dias) {
        capturar(() -> registrarDespesa(descricao, valor, categoria, hoje().plusDays(dias)));
    }

    @Dado("que eu registro a despesa {string} de {string} na categoria {string} com data no mês passado")
    public void despesaMesPassado(String descricao, String valor, String categoria) {
        registrarDespesa(descricao, valor, categoria, hoje().minusMonths(1).withDayOfMonth(10));
    }

    @Quando("eu tento excluir a despesa")
    public void tentarExcluir() {
        capturar(() -> despesas.excluir(despesa.id()));
    }

    @Entao("o total de despesas do mês deve ser {string}")
    public void totalDeDespesas(String valor) {
        assertEquals(valor, consultas.resumo(YearMonth.from(hoje())).despesas().toString());
    }

    @Entao("o resultado do mês deve ser {string}")
    public void resultado(String valor) {
        assertEquals(valor, consultas.resumo(YearMonth.from(hoje())).resultado().toString());
    }

    private void registrarRepetindo(String descricao, String valor, String categoria, LocalDate data,
            Repeticao repeticao) {
        despesa = despesas.registrar(descricao, Dinheiro.de(valor), categoria, data, null, repeticao);
    }

    private LocalDate diaUmDoMesPassado() {
        return YearMonth.from(hoje()).minusMonths(1).atDay(1);
    }

    @Dado("que eu registro a despesa {string} de {string} na categoria {string} no dia 1 do mês passado, repetindo todo mês")
    public void repetindoTodoMes(String descricao, String valor, String categoria) {
        registrarRepetindo(descricao, valor, categoria, diaUmDoMesPassado(),
                new Repeticao(Repeticao.Tipo.MENSAL, null, false));
    }

    @Dado("que eu registro a despesa {string} de {string} na categoria {string} no dia 1 do mês passado, repetindo todo mês com valor variável")
    public void repetindoComValorVariavel(String descricao, String valor, String categoria) {
        registrarRepetindo(descricao, valor, categoria, diaUmDoMesPassado(),
                new Repeticao(Repeticao.Tipo.MENSAL, null, true));
    }

    @Dado("que eu registro a despesa {string} de {string} na categoria {string} no dia 1 do mês passado, repetindo por {int} meses")
    public void repetindoPorMeses(String descricao, String valor, String categoria, int meses) {
        registrarRepetindo(descricao, valor, categoria, diaUmDoMesPassado(),
                new Repeticao(Repeticao.Tipo.PARCELAS, meses, false));
    }

    @Quando("eu tento registrar a despesa {string} de {string} na categoria {string} hoje, repetindo por {int} meses")
    public void tentarRepetirPorMeses(String descricao, String valor, String categoria, int meses) {
        capturar(() -> registrarRepetindo(descricao, valor, categoria, hoje(),
                new Repeticao(Repeticao.Tipo.PARCELAS, meses, false)));
    }

    @Quando("a rotina de despesas que se repetem roda")
    public void rotinaDeDespesas() {
        despesas.lancarFixasDoDia();
    }

    private Long repeticao(String descricao) {
        return despesas.repeticoesDoMes().stream().filter(x -> x.recorrente().descricao().equals(descricao))
                .findFirst().orElseThrow(() -> new AssertionError("Sem repetição: " + descricao)).recorrente().id();
    }

    @Entao("a despesa {string} deve estar a lançar neste mês")
    public void aLancar(String descricao) {
        assertTrue(despesas.repeticoesDoMes().stream()
                .anyMatch(x -> x.recorrente().descricao().equals(descricao) && x.lancada().isEmpty()));
    }

    @Quando("eu lanço {string} com o valor {string}")
    public void lancar(String descricao, String valor) {
        despesas.lancarRepeticao(repeticao(descricao), Dinheiro.de(valor));
    }

    @Quando("eu encerro a repetição de {string}")
    public void encerrar(String descricao) {
        despesas.encerrarRepeticao(repeticao(descricao));
    }

    @Entao("a despesa lançada neste mês deve ser a {string}")
    public void repeticaoDoMes(String texto) {
        var lancadas = despesas.doMes(YearMonth.from(hoje()));
        assertEquals(1, lancadas.size());
        assertEquals(texto, despesas.repeticaoDe(lancadas.get(0)));
    }

    @Entao("o mês atual deve ter {int} despesa(s)")
    public void despesasDoMes(int quantidade) {
        assertEquals(quantidade, despesas.doMes(YearMonth.from(hoje())).size());
    }

    /* ---------- erros ---------- */

    @Entao("devo ver o erro {string}")
    public void erro(String mensagem) {
        assertNotNull(erro, "Nenhum erro foi lançado");
        assertEquals(mensagem, erro.getMessage());
    }

    @Entao("devo ver um erro contendo {string}")
    public void erroContendo(String trecho) {
        assertNotNull(erro, "Nenhum erro foi lançado");
        assertTrue(erro.getMessage().contains(trecho), "Mensagem: " + erro.getMessage());
    }
}
