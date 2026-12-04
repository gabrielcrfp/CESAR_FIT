package br.cesarfit.manutencao.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.manutencao.application.*;
import br.cesarfit.manutencao.domain.*;
import io.cucumber.java.Before;
import io.cucumber.java.pt.*;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

@CucumberContextConfiguration
@SpringBootTest
public class ManutencaoSteps {
    @Autowired JdbcTemplate jdbc;
    @Autowired GerenciarEquipamentos equipamentos;
    @Autowired RegistrarDefeito defeitos;
    @Autowired AbrirOrdem abrir;
    @Autowired AcaoNaOrdem.Iniciar iniciar;
    @Autowired AcaoNaOrdem.RegistrarIntervencao intervir;
    @Autowired AcaoNaOrdem.Concluir concluir;
    @Autowired ManutencaoRepository repositorio;

    private Equipamento equipamento;
    private Defeito defeito;
    private OrdemDeManutencao ordem;
    private String erro;

    @Before
    public void limpar() {
        JdbcTestUtils.deleteFromTables(jdbc, "registro_campos", "registro");
        erro = null;
    }

    private void tentar(Runnable r) {
        try { r.run(); } catch (RegraDeManutencaoViolada e) { erro = e.getMessage(); }
    }

    @Dado("o equipamento {string} com patrimônio {string}")
    public void oEquipamento(String nome, String pat) { equipamento = equipamentos.salvar(null, nome, pat, "Salão"); }

    @Quando("eu cadastro o equipamento {string} com patrimônio {string}")
    public void cadastro(String nome, String pat) { tentar(() -> equipamentos.salvar(null, nome, pat, "")); }

    @Quando("eu registro um defeito {string} de gravidade {string} no equipamento {long}")
    public void defeitoEm(String desc, String g, Long id) { tentar(() -> defeitos.executar(id, desc, g)); }

    @Dado("um defeito {string} de gravidade {string} nesse equipamento")
    public void umDefeito(String desc, String g) { defeito = defeitos.executar(equipamento.id(), desc, g); }

    @Quando("eu abro uma ordem para {string}")
    public void abroOrdem(String resp) { ordem = abrir.executar(defeito.id(), resp); }

    @Quando("eu inicio a ordem")
    public void inicio() { ordem = iniciar.executar(ordem.id(), null); }

    @Quando("registro a intervenção {string}")
    public void intervencao(String t) { ordem = intervir.executar(ordem.id(), t); }

    @Quando("concluo a ordem")
    public void concluo() { ordem = concluir.executar(ordem.id(), null); }

    @Quando("tento concluir a ordem")
    public void tentoConcluir() { tentar(() -> concluir.executar(ordem.id(), null)); }

    @Então("vejo o erro {string}")
    public void vejoErro(String m) { assertThat(erro).isEqualTo(m); }

    @Então("a ordem tem prioridade {string} e estado {string}")
    public void ordemCom(String p, String e) {
        OrdemDeManutencao o = repositorio.ordem(ordem.id()).orElseThrow();
        assertThat(o.prioridade().name()).isEqualTo(p);
        assertThat(o.estado().name()).isEqualTo(e);
    }

    @Então("o equipamento fica {string}")
    public void equipamentoFica(String s) {
        assertThat(repositorio.equipamento(equipamento.id()).orElseThrow().situacao().name()).isEqualTo(s);
    }

    @Então("o defeito fica {string}")
    public void defeitoFica(String s) {
        assertThat(repositorio.defeito(defeito.id()).orElseThrow().situacao().name()).isEqualTo(s);
    }
}
