package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.*;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Esqueci minha senha: a pessoa confirma o mesmo dado do cadastro do primeiro acesso
 * (aluno: data de nascimento; professor: telefone) e define uma senha nova.
 */
@Service
public class RecuperarSenha {
    private final Identificacao identificacao;
    private final ContaDeAcessoRepository contas;
    private final CifradorDeSenha cifrador;

    public RecuperarSenha(Identificacao identificacao, ContaDeAcessoRepository contas, CifradorDeSenha cifrador) {
        this.identificacao = identificacao;
        this.contas = contas;
        this.cifrador = cifrador;
    }

    @Transactional
    public Sessao executar(String identificador, String confirmacao, String senha, String repeticao) {
        PessoasDoAcesso.Pessoa pessoa = identificacao.pessoa(Identificacao.limpo(identificador));
        ContaDeAcesso conta = contas.daPessoa(pessoa.perfil(), pessoa.id())
                .orElseThrow(() -> new RegraDeAcessoViolada(
                        "Você ainda não criou sua senha. Deixe a senha em branco e clique em Entrar para o primeiro acesso"));
        Identificacao.conferirDadoDoCadastro(pessoa, confirmacao);
        conta.redefinirSenha(NovaSenha.confirmada(senha, repeticao), cifrador, LocalDateTime.now());
        contas.salvar(conta);
        return new Sessao(pessoa.perfil(), pessoa.id(), pessoa.nome());
    }
}
