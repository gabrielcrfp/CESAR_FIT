package br.cesarfit.treino.infrastructure.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstrutorJpaRepository extends JpaRepository<InstrutorJpa, Long> {
    List<InstrutorJpa> findAllByOrderByIdAsc();
}
