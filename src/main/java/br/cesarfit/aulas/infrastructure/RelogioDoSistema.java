package br.cesarfit.aulas.infrastructure;

import br.cesarfit.aulas.application.Relogio;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Component;

/** Hora oficial da academia (Recife). */
@Component
public class RelogioDoSistema implements Relogio {
    private static final ZoneId FUSO = ZoneId.of("America/Recife");

    @Override
    public LocalDateTime agora() {
        return LocalDateTime.now(FUSO);
    }
}
