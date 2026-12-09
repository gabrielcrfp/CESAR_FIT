package br.cesarfit.aulas.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Política padrão: com 3 faltas nos últimos 30 dias, o aluno fica 7 dias sem reservar,
 * contados a partir da falta mais recente.
 */
public class LimiteDeFaltasNoPeriodo implements PoliticaDeFaltas {
    public static final LimiteDeFaltasNoPeriodo PADRAO = new LimiteDeFaltasNoPeriodo(3, 30, 7);

    private final int limite;
    private final int janelaDias;
    private final int bloqueioDias;

    public LimiteDeFaltasNoPeriodo(int limite, int janelaDias, int bloqueioDias) {
        this.limite = limite;
        this.janelaDias = janelaDias;
        this.bloqueioDias = bloqueioDias;
    }

    @Override
    public Optional<LocalDate> liberadoEm(List<LocalDate> datasDasFaltas, LocalDate hoje) {
        List<LocalDate> recentes = datasDasFaltas.stream()
                .filter(d -> !d.isAfter(hoje) && !d.isBefore(hoje.minusDays(janelaDias))).sorted().toList();
        if (recentes.size() < limite) return Optional.empty();
        LocalDate liberacao = recentes.get(recentes.size() - 1).plusDays(bloqueioDias);
        return hoje.isBefore(liberacao) ? Optional.of(liberacao) : Optional.empty();
    }

    @Override
    public String descricao() {
        return limite + " faltas nos últimos " + janelaDias + " dias";
    }
}
