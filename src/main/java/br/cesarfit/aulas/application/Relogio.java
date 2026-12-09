package br.cesarfit.aulas.application;

import java.time.LocalDateTime;

/** Porta: data e hora atuais no fuso da academia. Nos testes é substituída por um relógio fixo. */
public interface Relogio {
    LocalDateTime agora();
}
