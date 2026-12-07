package br.cesarfit.acesso.infrastructure;

import br.cesarfit.acesso.Perfil;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContaDeAcessoJpaRepository extends JpaRepository<ContaDeAcessoJpa, Long> {
    Optional<ContaDeAcessoJpa> findByPerfilAndPessoaId(Perfil perfil, Long pessoaId);
}
