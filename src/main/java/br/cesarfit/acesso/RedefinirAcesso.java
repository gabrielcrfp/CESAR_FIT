package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.ContaDeAcesso;
import br.cesarfit.acesso.domain.ContaDeAcessoRepository;
import br.cesarfit.acesso.domain.PedidoDeRedefinicaoRepository;
import br.cesarfit.acesso.domain.RegraDeAcessoViolada;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestão: consulta a situação do acesso de um aluno ou professor e redefine quando a pessoa esquece a senha.
 * Redefinir apaga a conta; no próximo login a pessoa faz o primeiro acesso de novo.
 * Se a pessoa tinha um pedido de "esqueci minha senha" pendente, ele fica liberado.
 */
@Service
public class RedefinirAcesso {
    public record Situacao(boolean temSenha, LocalDateTime criadaEm, LocalDateTime senhaAlteradaEm) {}

    private final ContaDeAcessoRepository contas;
    private final PessoasDoAcesso pessoas;
    private final PedidoDeRedefinicaoRepository pedidos;

    public RedefinirAcesso(ContaDeAcessoRepository contas, PessoasDoAcesso pessoas, PedidoDeRedefinicaoRepository pedidos) {
        this.contas = contas;
        this.pessoas = pessoas;
        this.pedidos = pedidos;
    }

    @Transactional(readOnly = true)
    public Situacao situacao(Perfil perfil, Long pessoaId) {
        pessoa(perfil, pessoaId);
        Optional<ContaDeAcesso> conta = contas.daPessoa(perfil, pessoaId);
        return conta.map(c -> new Situacao(true, c.criadaEm(), c.senhaAlteradaEm()))
                .orElse(new Situacao(false, null, null));
    }

    @Transactional
    public void executar(Perfil perfil, Long pessoaId) {
        pessoa(perfil, pessoaId);
        ContaDeAcesso conta = contas.daPessoa(perfil, pessoaId)
                .orElseThrow(() -> new RegraDeAcessoViolada("Essa pessoa ainda não criou senha"));
        contas.excluir(conta);
        pedidos.pendenteDa(perfil, pessoaId).ifPresent(pedido -> {
            pedido.liberar(LocalDateTime.now());
            pedidos.salvar(pedido);
        });
    }

    private void pessoa(Perfil perfil, Long pessoaId) {
        pessoas.porId(perfil, pessoaId).orElseThrow(() -> new RegraDeAcessoViolada("Pessoa não encontrada"));
    }
}
