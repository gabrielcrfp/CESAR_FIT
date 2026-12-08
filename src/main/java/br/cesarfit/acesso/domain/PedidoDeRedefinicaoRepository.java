package br.cesarfit.acesso.domain;

import br.cesarfit.acesso.Perfil;
import java.util.List;
import java.util.Optional;

public interface PedidoDeRedefinicaoRepository {
    Optional<PedidoDeRedefinicao> porId(Long id);

    Optional<PedidoDeRedefinicao> pendenteDa(Perfil perfil, Long pessoaId);

    /** Pedidos ainda sem resposta, do mais antigo para o mais novo. */
    List<PedidoDeRedefinicao> pendentes();

    PedidoDeRedefinicao salvar(PedidoDeRedefinicao pedido);
}
