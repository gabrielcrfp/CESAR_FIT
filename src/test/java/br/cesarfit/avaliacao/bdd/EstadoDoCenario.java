package br.cesarfit.avaliacao.bdd;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import br.cesarfit.avaliacao.domain.Meta;
import io.cucumber.spring.ScenarioScope;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Dados compartilhados entre os passos de um mesmo cenário. */
@Component
@ScenarioScope
public class EstadoDoCenario {
    private Map<String, Long> alunos = new HashMap<>();
    private Long alunoId;
    private Avaliacao avaliacaoInicial;
    private Meta meta;
    private ErroDeNegocio erro;

    public void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (ErroDeNegocio e) {
            definirErro(e);
        }
    }

    // O bean é um proxy de escopo: o estado só pode ser lido e gravado por métodos.
    public void definirErro(ErroDeNegocio e) { erro = e; }
    public ErroDeNegocio erro() { return erro; }
    public Map<String, Long> alunos() { return alunos; }
    public Long alunoId() { return alunoId; }
    public void definirAluno(String nome, Long id) { alunos.put(nome, id); alunoId = id; }
    public Avaliacao avaliacaoInicial() { return avaliacaoInicial; }
    public void definirAvaliacaoInicial(Avaliacao a) { avaliacaoInicial = a; }
    public Meta meta() { return meta; }
    public void definirMeta(Meta m) { meta = m; }
}
