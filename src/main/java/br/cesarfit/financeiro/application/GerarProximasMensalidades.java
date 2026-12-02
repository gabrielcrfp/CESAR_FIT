package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.application.MatriculasPort.MatriculaInfo;
import br.cesarfit.financeiro.domain.DiaDeVencimento;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Gera as mensalidades que vencem nos próximos dias (de hoje até hoje + antecedência)
 * para todas as matrículas ativas.
 *
 * Regras:
 * - entram apenas matrículas ATIVAS (renovada, vencida ou cancelada ficam de fora, para não cobrar em dobro);
 * - o vencimento é o dia da contratação, ajustado ao fim do mês; quem não vence na janela fica para outro dia;
 * - quem já tem a mensalidade daquela competência é pulado, então rodar de novo não duplica;
 * - nenhuma mensalidade nasce vencida, porque a janela começa hoje;
 * - cada mensalidade é gerada na sua própria transação: uma recusa não impede as demais.
 */
public class GerarProximasMensalidades {
    public static final int ANTECEDENCIA_PADRAO = 7;

    public record Recusa(Long matriculaId, String aluno, String motivo) {
    }

    public record Resultado(LocalDate de, LocalDate ate, List<Mensalidade> geradas, int jaExistiam,
            int foraDaJanela, List<Recusa> recusadas) {
    }

    private final TransacaoFinanceira transacao;
    private final GerarMensalidade gerarMensalidade;
    private final MensalidadeRepository mensalidades;
    private final MatriculasPort matriculas;
    private final Clock relogio;
    private final int antecedenciaEmDias;

    public GerarProximasMensalidades(TransacaoFinanceira transacao, GerarMensalidade gerarMensalidade,
            MensalidadeRepository mensalidades, MatriculasPort matriculas, Clock relogio, int antecedenciaEmDias) {
        if (antecedenciaEmDias < 1 || antecedenciaEmDias > 28) {
            throw new IllegalArgumentException("A antecedência deve ser de 1 a 28 dias");
        }
        this.transacao = transacao;
        this.gerarMensalidade = gerarMensalidade;
        this.mensalidades = mensalidades;
        this.matriculas = matriculas;
        this.relogio = relogio;
        this.antecedenciaEmDias = antecedenciaEmDias;
    }

    public int antecedenciaEmDias() {
        return antecedenciaEmDias;
    }

    public Resultado executar() {
        LocalDate de = LocalDate.now(relogio);
        LocalDate ate = de.plusDays(antecedenciaEmDias);
        List<Mensalidade> geradas = new ArrayList<>();
        List<Recusa> recusadas = new ArrayList<>();
        int jaExistiam = 0;
        int foraDaJanela = 0;
        List<MatriculaInfo> todas = transacao.executar(matriculas::matriculas);
        for (MatriculaInfo matricula : todas) {
            if (!"ATIVA".equals(matricula.situacao())) continue;
            Optional<LocalDate> vencimento = DiaDeVencimento.daContratacao(matricula.contratadaEm())
                    .vencimentoEntre(de, ate);
            if (vencimento.isEmpty()) {
                foraDaJanela++;
                continue;
            }
            YearMonth competencia = YearMonth.from(vencimento.get());
            if (mensalidades.existe(matricula.matriculaId(), competencia)) {
                jaExistiam++;
                continue;
            }
            try {
                geradas.add(gerarMensalidade.executar(matricula.matriculaId(), competencia, vencimento.get()));
            } catch (ErroFinanceiro e) {
                recusadas.add(new Recusa(matricula.matriculaId(), matricula.alunoNome(), e.getMessage()));
            }
        }
        return new Resultado(de, ate, geradas, jaExistiam, foraDaJanela, recusadas);
    }
}
