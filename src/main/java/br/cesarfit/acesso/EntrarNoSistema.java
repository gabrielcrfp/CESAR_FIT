package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.CifradorDeSenha;
import br.cesarfit.acesso.domain.ContaDeAcesso;
import br.cesarfit.acesso.domain.ContaDeAcessoRepository;
import br.cesarfit.acesso.domain.RegraDeAcessoViolada;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Login único. O tipo de conta é reconhecido pelo que a pessoa digita: CPF (aluno), CREF (professor, ativo)
 * ou usuário da gestão. Aluno e professor entram com a senha da sua conta de acesso; quem ainda não tem conta
 * recebe a indicação de primeiro acesso, para criar a senha.
 */
@Service
public class EntrarNoSistema {
    /** Resultado: a sessão aberta, ou o pedido de primeiro acesso com o dado de confirmação exigido. */
    public record Entrada(Sessao sessao, boolean primeiroAcesso, String nome, String confirmacao) {
        static Entrada aberta(Sessao sessao) {
            return new Entrada(sessao, false, sessao.nome(), null);
        }
    }

    private final Identificacao identificacao;
    private final ContaDeAcessoRepository contas;
    private final CifradorDeSenha cifrador;
    private final String usuarioGestao;
    private final String senhaGestao;

    public EntrarNoSistema(Identificacao identificacao, ContaDeAcessoRepository contas, CifradorDeSenha cifrador,
            @Value("${cesarfit.gestao.usuario:gestao}") String usuarioGestao,
            @Value("${cesarfit.gestao.senha:gestao123}") String senhaGestao) {
        this.identificacao = identificacao;
        this.contas = contas;
        this.cifrador = cifrador;
        this.usuarioGestao = usuarioGestao;
        this.senhaGestao = senhaGestao;
    }

    @Transactional(readOnly = true)
    public Entrada executar(String identificador, String senha) {
        String informado = Identificacao.limpo(identificador);
        if (Identificacao.reconhecer(informado) == Perfil.GESTAO) return Entrada.aberta(gestao(informado, senha));
        PessoasDoAcesso.Pessoa pessoa = identificacao.pessoa(informado);
        Optional<ContaDeAcesso> conta = contas.daPessoa(pessoa.perfil(), pessoa.id());
        if (conta.isEmpty()) {
            return new Entrada(null, true, pessoa.nome(), pessoa.perfil() == Perfil.ALUNO ? "nascimento" : "telefone");
        }
        if (senha == null || senha.isEmpty()) throw new RegraDeAcessoViolada("Informe sua senha");
        if (!conta.get().aceita(senha, cifrador)) {
            throw new RegraDeAcessoViolada(pessoa.perfil() == Perfil.ALUNO ? "CPF ou senha incorretos" : "CREF ou senha incorretos");
        }
        return Entrada.aberta(new Sessao(pessoa.perfil(), pessoa.id(), pessoa.nome()));
    }

    private Sessao gestao(String usuario, String senha) {
        if (!usuarioGestao.equals(usuario) || !senhaGestao.equals(senha)) {
            throw new RegraDeAcessoViolada("Usuário ou senha da gestão inválidos");
        }
        return new Sessao(Perfil.GESTAO, null, "Gestão");
    }
}
