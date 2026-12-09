package br.cesarfit.financeiro.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.cesarfit.Operacoes;
import br.cesarfit.Registro;
import br.cesarfit.financeiro.application.ConsultarFinanceiro;
import br.cesarfit.financeiro.application.GerarProximasMensalidades;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.infrastructure.agendamento.GeracaoAutomaticaDeMensalidades;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Autowired;

public class LoteSteps {
    private static final AtomicInteger SEQUENCIA_CPF = new AtomicInteger(300000000);

    @Autowired private Operacoes operacoes;
    @Autowired private GerarProximasMensalidades gerarProximasMensalidades;
    @Autowired private GeracaoAutomaticaDeMensalidades geracaoAutomatica;
    @Autowired private ConsultarFinanceiro consultas;

    private final Map<String, Long> alunos = new HashMap<>();
    private final Map<String, Long> matriculas = new HashMap<>();
    private final Map<String, Long> planos = new HashMap<>();
    private GerarProximasMensalidades.Resultado resultado;

    @Before
    public void limpar() {
        alunos.clear();
        matriculas.clear();
        planos.clear();
        resultado = null;
    }

    private LocalDate hoje() {
        return consultas.hoje();
    }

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

    private Map<String, String> camposDoAluno(String nome, String situacao) {
        return new HashMap<>(Map.of("cpf", novoCpf(), "email", nome.toLowerCase() + "@cesarfit.com",
                "telefone", "81999990000", "nascimento", "1998-04-12", "situacao", situacao));
    }

    @Dado("que {string} tem matrícula ativa no plano de R$ {int},{int}")
    public void matriculaAtiva(String nome, int reais, int centavos) {
        Long planoId = operacoes.salvar("plano", "Plano " + nome, reais + centavos / 100.0, null, "",
                Map.of("duracao", "30")).id;
        var cadastro = operacoes.cadastrarAluno(null, nome, camposDoAluno(nome, "ATIVO"), planoId);
        List<Registro> historico = cadastro.matriculas();
        alunos.put(nome, cadastro.aluno().id);
        planos.put(nome, planoId);
        matriculas.put(nome, historico.get(historico.size() - 1).id);
    }

    @Dado("que {string} ficou inativo")
    public void alunoInativo(String nome) {
        Registro aluno = operacoes.cadastrarAluno(alunos.get(nome), nome, camposDoAluno(nome, "INATIVO"), null).aluno();
        assertEquals("INATIVO", aluno.estado);
    }

    @Dado("que a matrícula de {string} foi cancelada")
    public void matriculaCancelada(String nome) {
        operacoes.salvar("cancelarMatricula", "Cancelamento", 0, matriculas.get(nome), "", Map.of());
    }

    @Dado("que {string} renovou a matrícula")
    public void renovou(String nome) {
        Registro nova = operacoes.salvar("matricula", "Renovação", 0, alunos.get(nome),
                planos.get(nome).toString(), Map.of());
        matriculas.put(nome, nova.id);
    }

    @Quando("eu gero as próximas mensalidades")
    public void gerarProximas() {
        resultado = gerarProximasMensalidades.executar();
    }

    @Quando("a geração automática roda")
    public void geracaoAutomaticaRoda() {
        resultado = geracaoAutomatica.executar().orElseThrow();
        var ultima = geracaoAutomatica.ultimaExecucao().orElseThrow();
        assertEquals(false, ultima.manual());
        assertEquals(resultado.geradas().size(), ultima.geradas());
    }

    @Entao("o lote deve gerar {int} mensalidade(s)")
    public void geradas(int quantidade) {
        assertEquals(quantidade, resultado.geradas().size());
    }

    @Entao("o lote deve pular {int} mensalidade(s) que já existia(m)")
    public void puladas(int quantidade) {
        assertEquals(quantidade, resultado.jaExistiam());
    }

    @Entao("o lote deve recusar {string} com o motivo {string}")
    public void recusada(String nome, String motivo) {
        assertTrue(resultado.recusadas().stream()
                .anyMatch(r -> r.matriculaId().equals(matriculas.get(nome)) && r.motivo().equals(motivo)),
                "Recusas: " + resultado.recusadas());
    }

    @Entao("{string} não deve ter mensalidade no lote")
    public void semMensalidade(String nome) {
        assertFalse(resultado.geradas().stream().anyMatch(m -> m.alunoId().equals(alunos.get(nome))));
    }

    @Entao("{string} deve ter só uma mensalidade no lote")
    public void soUma(String nome) {
        assertEquals(1, resultado.geradas().stream().filter(m -> m.alunoId().equals(alunos.get(nome))).count());
    }

    @Entao("a mensalidade de {string} deve vencer no dia da matrícula, com o valor {string}")
    public void venceNoDiaDaMatricula(String nome, String valor) {
        Mensalidade m = daLote(nome);
        assertEquals(hoje(), m.vencimento());
        assertEquals(valor, m.valorOriginal().toString());
    }

    @Entao("nenhuma mensalidade gerada deve vencer antes de hoje nem depois de {int} dias")
    public void dentroDaJanela(int dias) {
        assertFalse(resultado.geradas().isEmpty());
        assertTrue(resultado.geradas().stream()
                .allMatch(m -> !m.vencimento().isBefore(hoje()) && !m.vencimento().isAfter(hoje().plusDays(dias))));
        assertEquals(hoje(), resultado.de());
        assertEquals(hoje().plusDays(dias), resultado.ate());
    }

    private Mensalidade daLote(String nome) {
        return resultado.geradas().stream().filter(m -> m.alunoId().equals(alunos.get(nome))).findFirst()
                .orElseThrow(() -> new AssertionError("Sem mensalidade para " + nome));
    }
}
