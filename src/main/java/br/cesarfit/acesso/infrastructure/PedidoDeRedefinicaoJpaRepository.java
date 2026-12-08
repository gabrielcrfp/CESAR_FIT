package br.cesarfit.acesso.infrastructure;

import br.cesarfit.acesso.Perfil;
import br.cesarfit.acesso.domain.PedidoDeRedefinicao;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoDeRedefinicaoJpaRepository extends JpaRepository<PedidoDeRedefinicaoJpa, Long> {
    Optional<PedidoDeRedefinicaoJpa> findFirstByPerfilAndPessoaIdAndEstado(Perfil perfil, Long pessoaId,
            PedidoDeRedefinicao.Estado estado);

    List<PedidoDeRedefinicaoJpa> findByEstadoOrderByPedidoEmAscIdAsc(PedidoDeRedefinicao.Estado estado);
}
