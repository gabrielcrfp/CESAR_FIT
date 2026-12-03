package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.application.MatriculasPort.MatriculaInfo;
import br.cesarfit.financeiro.application.MatriculasPort.PlanoInfo;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.PlanoDeCobranca;
import br.cesarfit.financeiro.domain.PlanoDeCobrancaRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Troca o plano cobrado de uma matrícula a partir da próxima fatura.
 * Pode ser pedida a partir de qualquer mensalidade (inclusive quitada); as já geradas não mudam.
 */
public class TrocarPlanoDaCobranca {
    private final TransacaoFinanceira transacao;
    private final PlanoDeCobrancaRepository planosDeCobranca;
    private final MatriculasPort matriculas;
    private final Clock relogio;

    public TrocarPlanoDaCobranca(TransacaoFinanceira transacao, PlanoDeCobrancaRepository planosDeCobranca,
            MatriculasPort matriculas, Clock relogio) {
        this.transacao = transacao;
        this.planosDeCobranca = planosDeCobranca;
        this.matriculas = matriculas;
        this.relogio = relogio;
    }

    public PlanoInfo executar(Long matriculaId, Long planoId) {
        return transacao.executar(() -> {
            MatriculaInfo matricula = matriculas.matricula(matriculaId)
                    .orElseThrow(() -> new ErroFinanceiro("Matrícula não encontrada"));
            if (!"ATIVA".equals(matricula.situacao())) {
                throw new ErroFinanceiro("Só matrícula ativa pode trocar de plano");
            }
            PlanoInfo novo = matriculas.plano(planoId).orElseThrow(() -> new ErroFinanceiro("Plano não encontrado"));
            LocalDate hoje = LocalDate.now(relogio);
            var atual = planosDeCobranca.daMatricula(matriculaId);
            Long planoAtual = atual.map(PlanoDeCobranca::planoId).orElse(matricula.planoId());
            if (Objects.equals(planoAtual, novo.planoId())) {
                throw new ErroFinanceiro("O aluno já é cobrado no plano " + novo.nome());
            }
            if (planoAtual == null) throw new ErroFinanceiro("Plano atual da matrícula não encontrado");
            PlanoDeCobranca plano = atual
                    .orElseGet(() -> PlanoDeCobranca.doPlanoDaMatricula(matriculaId, matricula.planoId()));
            plano.trocarPara(novo.planoId(), hoje);
            planosDeCobranca.salvar(plano);
            return novo;
        });
    }

    /** Plano efetivo da matrícula para as próximas faturas. */
    public static MatriculaInfo comPlanoDeCobranca(MatriculaInfo m, PlanoDeCobrancaRepository planos,
            MatriculasPort matriculas) {
        return planos.daMatricula(m.matriculaId()).flatMap(p -> matriculas.plano(p.planoId()))
                .map(p -> new MatriculaInfo(m.matriculaId(), m.alunoId(), m.alunoNome(), p.nome(), p.valor(),
                        m.situacao(), m.alunoAtivo(), m.contratadaEm(), p.planoId(), m.alunoCpf()))
                .orElse(m);
    }
}
