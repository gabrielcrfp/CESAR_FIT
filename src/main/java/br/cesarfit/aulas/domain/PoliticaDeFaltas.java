package br.cesarfit.aulas.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Padrão Strategy: decide se as faltas do aluno bloqueiam novas reservas, e até quando. */
public interface PoliticaDeFaltas {
    /** Dia em que o aluno volta a poder reservar, se estiver bloqueado hoje. */
    Optional<LocalDate> liberadoEm(List<LocalDate> datasDasFaltas, LocalDate hoje);

    /** Texto da regra, para a mensagem de recusa. */
    String descricao();
}
