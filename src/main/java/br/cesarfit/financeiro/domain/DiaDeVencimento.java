package br.cesarfit.financeiro.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

/**
 * Dia do mês em que as mensalidades de uma matrícula vencem: o mesmo dia da contratação.
 * Em meses mais curtos (31 em novembro, 30 em fevereiro) vence no último dia do mês.
 */
public record DiaDeVencimento(int dia) {
    public static final int PADRAO = 10;

    public DiaDeVencimento {
        if (dia < 1 || dia > 31) throw new ErroFinanceiro("O dia de vencimento deve ser de 1 a 31");
    }

    /** Dia da data de contratação; sem data conhecida, usa o dia padrão. */
    public static DiaDeVencimento daContratacao(LocalDate contratacao) {
        return new DiaDeVencimento(contratacao == null ? PADRAO : contratacao.getDayOfMonth());
    }

    public LocalDate em(YearMonth competencia) {
        return competencia.atDay(Math.min(dia, competencia.lengthOfMonth()));
    }

    /**
     * O vencimento que cai entre {@code de} e {@code ate} (inclusive), se houver.
     * A janela tem no máximo alguns dias, então basta olhar o mês de início e o seguinte.
     */
    public Optional<LocalDate> vencimentoEntre(LocalDate de, LocalDate ate) {
        YearMonth mes = YearMonth.from(de);
        for (YearMonth candidato : new YearMonth[] {mes, mes.plusMonths(1)}) {
            LocalDate vencimento = em(candidato);
            if (!vencimento.isBefore(de) && !vencimento.isAfter(ate)) return Optional.of(vencimento);
        }
        return Optional.empty();
    }
}
