package br.cesarfit.aulas.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Repositório do agregado Aula: a aula é carregada e gravada sempre junto com as suas reservas. */
public interface AulaRepository {
    Optional<Aula> porId(Long id);
    Optional<Aula> daReserva(Long reservaId);
    List<Aula> todas();
    List<Aula> doDia(LocalDate data);
    Aula salvar(Aula aula);
}
