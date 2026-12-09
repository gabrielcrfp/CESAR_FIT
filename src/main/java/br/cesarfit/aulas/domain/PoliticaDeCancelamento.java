package br.cesarfit.aulas.domain;

import java.time.LocalDateTime;

/** Padrão Strategy: decide se o aluno ainda pode cancelar a reserva. Trocar a regra não mexe na Aula. */
public interface PoliticaDeCancelamento {
    void validar(Aula aula, Reserva reserva, LocalDateTime agora);

    default boolean permite(Aula aula, Reserva reserva, LocalDateTime agora) {
        try {
            validar(aula, reserva, agora);
            return true;
        } catch (RegraDeAulaViolada e) {
            return false;
        }
    }
}
