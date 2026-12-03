package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.application.MatriculasPort.MatriculaInfo;
import br.cesarfit.financeiro.domain.Dinheiro;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import br.cesarfit.financeiro.domain.PlanoDeCobrancaRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Gera a mensalidade de uma matrícula para uma competência, com o valor do plano cobrado
 * (o da matrícula ou, se houve troca, o plano de cobrança).
 * Regras: matrícula existente e não cancelada; aluno ativo; uma mensalidade por matrícula e competência;
 * no máximo um mês à frente (pode ser de meses passados, para lançar uma mensalidade atrasada).
 */
public class GerarMensalidade {
    private final TransacaoFinanceira transacao;
    private final MensalidadeRepository mensalidades;
    private final MatriculasPort matriculas;
    private final PlanoDeCobrancaRepository planosDeCobranca;
    private final Clock relogio;

    public GerarMensalidade(TransacaoFinanceira transacao, MensalidadeRepository mensalidades,
            MatriculasPort matriculas, PlanoDeCobrancaRepository planosDeCobranca, Clock relogio) {
        this.planosDeCobranca = planosDeCobranca;
        this.transacao = transacao;
        this.mensalidades = mensalidades;
        this.matriculas = matriculas;
        this.relogio = relogio;
    }

    public Mensalidade executar(Long matriculaId, YearMonth competencia, LocalDate vencimento) {
        return transacao.executar(() -> {
            if (matriculaId == null) throw new ErroFinanceiro("Selecione a matrícula");
            MatriculaInfo matricula = matriculas.matricula(matriculaId)
                    .map(m -> TrocarPlanoDaCobranca.comPlanoDeCobranca(m, planosDeCobranca, matriculas))
                    .orElseThrow(() -> new ErroFinanceiro("Matrícula não encontrada"));
            if ("CANCELADA".equals(matricula.situacao())) {
                throw new ErroFinanceiro("Matrícula cancelada não gera mensalidade");
            }
            if (!matricula.alunoAtivo()) throw new ErroFinanceiro("Aluno inativo não gera mensalidade");
            if (competencia == null) throw new ErroFinanceiro("Informe a competência (mês de referência)");
            if (competencia.isAfter(YearMonth.now(relogio).plusMonths(1))) {
                throw new ErroFinanceiro("Só é possível gerar mensalidades até o próximo mês");
            }
            if (mensalidades.existe(matriculaId, competencia)) {
                throw new ErroFinanceiro("Esta matrícula já tem mensalidade para " + competencia);
            }
            Mensalidade nova = Mensalidade.gerar(matricula.alunoId(), matriculaId, competencia,
                    Dinheiro.de(matricula.valorDoPlano()), vencimento, matricula.plano());
            return mensalidades.salvar(nova);
        });
    }
}
