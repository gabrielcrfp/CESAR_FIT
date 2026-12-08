package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.*;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Esqueci minha senha: a pessoa informa o usuário (CPF ou CREF) e o pedido vai para a gestão.
 * A senha não muda aqui; a senha atual continua valendo até a gestão liberar a redefinição.
 * Um pedido pendente por pessoa: pedir de novo não cria outro.
 */
@Service
public class PedirRedefinicaoDeSenha {
    public record Resultado(boolean novo, String mensagem) {}

    private final Identificacao identificacao;
    private final ContaDeAcessoRepository contas;
    private final PedidoDeRedefinicaoRepository pedidos;

    public PedirRedefinicaoDeSenha(Identificacao identificacao, ContaDeAcessoRepository contas,
            PedidoDeRedefinicaoRepository pedidos) {
        this.identificacao = identificacao;
        this.contas = contas;
        this.pedidos = pedidos;
    }

    @Transactional
    public synchronized Resultado executar(String identificador) {
        PessoasDoAcesso.Pessoa pessoa = identificacao.pessoa(Identificacao.limpo(identificador));
        if (contas.daPessoa(pessoa.perfil(), pessoa.id()).isEmpty()) {
            throw new RegraDeAcessoViolada(
                    "Você ainda não criou sua senha. Deixe a senha em branco e clique em Entrar para o primeiro acesso");
        }
        if (pedidos.pendenteDa(pessoa.perfil(), pessoa.id()).isPresent()) {
            return new Resultado(false, "Você já tem um pedido aguardando a gestão. Procure a recepção da academia.");
        }
        pedidos.salvar(PedidoDeRedefinicao.abrir(pessoa.perfil(), pessoa.id(), LocalDateTime.now()));
        return new Resultado(true, "Pedido enviado à gestão. Procure a recepção para confirmar sua identidade; "
                + "quando for liberado, entre deixando a senha em branco para criar uma nova.");
    }
}
