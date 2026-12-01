package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import br.cesarfit.avaliacao.domain.Medida;
import br.cesarfit.avaliacao.domain.Valor;
import br.cesarfit.avaliacao.application.comandos.RegistrarAvaliacaoComando;

public class RegistrarAvaliacao extends ProcessoDeRegistro<RegistrarAvaliacaoComando, Avaliacao> {
    private final AvaliacaoRepository avaliacoes;
    private final AlunosPort alunos;

    public RegistrarAvaliacao(ExecutorTransacional transacao, AvaliacaoRepository avaliacoes, AlunosPort alunos) {
        super(transacao);
        this.avaliacoes = avaliacoes;
        this.alunos = alunos;
    }

    @Override
    protected void validar(RegistrarAvaliacaoComando comando) {
        if (comando.alunoId() == null) throw new ErroDeNegocio("Aluno é obrigatório");
        if (comando.valor() == null) throw new ErroDeNegocio("Dados inválidos");
    }

    @Override
    protected Object carregar(RegistrarAvaliacaoComando comando) {
        return alunos.confirmar(comando.alunoId());
    }

    @Override
    protected Avaliacao aplicarRegra(Object contexto, RegistrarAvaliacaoComando comando) {
        return Avaliacao.registrar((Long) contexto, new Medida(comando.medida(), comando.unidade()),
                new Valor(comando.valor()), comando.data());
    }

    @Override
    protected void persistir(Avaliacao resultado) {
        avaliacoes.salvar(resultado);
    }
}
