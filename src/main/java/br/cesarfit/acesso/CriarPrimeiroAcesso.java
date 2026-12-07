package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.*;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Primeiro acesso: a pessoa confirma um dado do cadastro (aluno: data de nascimento; professor: telefone)
 * e cria a senha. A conta só pode ser criada uma vez; para recomeçar, a gestão redefine o acesso.
 */
@Service
public class CriarPrimeiroAcesso {
    private final Identificacao identificacao;
    private final ContaDeAcessoRepository contas;
    private final CifradorDeSenha cifrador;

    public CriarPrimeiroAcesso(Identificacao identificacao, ContaDeAcessoRepository contas, CifradorDeSenha cifrador) {
        this.identificacao = identificacao;
        this.contas = contas;
        this.cifrador = cifrador;
    }

    @Transactional
    public Sessao executar(String identificador, String confirmacao, String senha, String repeticao) {
        PessoasDoAcesso.Pessoa pessoa = identificacao.pessoa(Identificacao.limpo(identificador));
        if (contas.daPessoa(pessoa.perfil(), pessoa.id()).isPresent()) {
            throw new RegraDeAcessoViolada("Você já criou sua senha. Entre com ela ou peça à gestão para redefinir o acesso");
        }
        Identificacao.conferirDadoDoCadastro(pessoa, confirmacao);
        ContaDeAcesso conta = ContaDeAcesso.criar(pessoa.perfil(), pessoa.id(), NovaSenha.confirmada(senha, repeticao),
                cifrador, LocalDateTime.now());
        contas.salvar(conta);
        return new Sessao(pessoa.perfil(), pessoa.id(), pessoa.nome());
    }
}
