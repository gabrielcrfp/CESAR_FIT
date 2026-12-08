package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestão: vê os pedidos de "esqueci minha senha" e responde depois de conferir a identidade da pessoa.
 * Liberar apaga a conta de acesso (a pessoa refaz o primeiro acesso); recusar mantém a senha atual.
 */
@Service
public class ResponderPedidoDeRedefinicao {
    public record Pendente(Long id, Perfil perfil, Long pessoaId, String nome, LocalDateTime pedidoEm) {}

    private final PedidoDeRedefinicaoRepository pedidos;
    private final ContaDeAcessoRepository contas;
    private final PessoasDoAcesso pessoas;

    public ResponderPedidoDeRedefinicao(PedidoDeRedefinicaoRepository pedidos, ContaDeAcessoRepository contas,
            PessoasDoAcesso pessoas) {
        this.pedidos = pedidos;
        this.contas = contas;
        this.pessoas = pessoas;
    }

    @Transactional(readOnly = true)
    public List<Pendente> pendentes() {
        return pedidos.pendentes().stream()
                .map(p -> new Pendente(p.id(), p.perfil(), p.pessoaId(),
                        pessoas.porId(p.perfil(), p.pessoaId()).map(PessoasDoAcesso.Pessoa::nome).orElse("Pessoa removida"),
                        p.pedidoEm()))
                .toList();
    }

    @Transactional
    public synchronized void liberar(Long pedidoId) {
        PedidoDeRedefinicao pedido = pedido(pedidoId);
        pedido.liberar(LocalDateTime.now());
        contas.daPessoa(pedido.perfil(), pedido.pessoaId()).ifPresent(contas::excluir);
        pedidos.salvar(pedido);
    }

    @Transactional
    public synchronized void recusar(Long pedidoId) {
        PedidoDeRedefinicao pedido = pedido(pedidoId);
        pedido.recusar(LocalDateTime.now());
        pedidos.salvar(pedido);
    }

    private PedidoDeRedefinicao pedido(Long id) {
        return pedidos.porId(id).orElseThrow(() -> new RegraDeAcessoViolada("Pedido não encontrado"));
    }
}
