package br.cesarfit.acesso.infrastructure;

import br.cesarfit.acesso.Perfil;
import br.cesarfit.acesso.domain.PedidoDeRedefinicao;
import br.cesarfit.acesso.domain.PedidoDeRedefinicaoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda os pedidos de redefinição na tabela `pedido_redefinicao_senha` (JPA). */
@Component
@Transactional
public class JpaPedidoDeRedefinicaoRepository implements PedidoDeRedefinicaoRepository {
    private final PedidoDeRedefinicaoJpaRepository jpa;

    public JpaPedidoDeRedefinicaoRepository(PedidoDeRedefinicaoJpaRepository jpa) {
        this.jpa = jpa;
    }

    private static PedidoDeRedefinicao paraDominio(PedidoDeRedefinicaoJpa l) {
        return PedidoDeRedefinicao.reconstituir(l.id, l.perfil, l.pessoaId, l.estado, l.pedidoEm, l.respondidoEm);
    }

    @Override
    public Optional<PedidoDeRedefinicao> porId(Long id) {
        return jpa.findById(id).map(JpaPedidoDeRedefinicaoRepository::paraDominio);
    }

    @Override
    public Optional<PedidoDeRedefinicao> pendenteDa(Perfil perfil, Long pessoaId) {
        return jpa.findFirstByPerfilAndPessoaIdAndEstado(perfil, pessoaId, PedidoDeRedefinicao.Estado.PENDENTE)
                .map(JpaPedidoDeRedefinicaoRepository::paraDominio);
    }

    @Override
    public List<PedidoDeRedefinicao> pendentes() {
        return jpa.findByEstadoOrderByPedidoEmAscIdAsc(PedidoDeRedefinicao.Estado.PENDENTE).stream()
                .map(JpaPedidoDeRedefinicaoRepository::paraDominio).toList();
    }

    @Override
    public PedidoDeRedefinicao salvar(PedidoDeRedefinicao pedido) {
        PedidoDeRedefinicaoJpa linha = pedido.id() == null ? new PedidoDeRedefinicaoJpa() : jpa.findById(pedido.id()).orElseThrow();
        linha.perfil = pedido.perfil();
        linha.pessoaId = pedido.pessoaId();
        linha.estado = pedido.estado();
        linha.pedidoEm = pedido.pedidoEm();
        linha.respondidoEm = pedido.respondidoEm();
        pedido.identificar(jpa.save(linha).id);
        return pedido;
    }
}
