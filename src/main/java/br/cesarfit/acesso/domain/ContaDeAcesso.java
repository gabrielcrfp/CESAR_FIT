package br.cesarfit.acesso.domain;

import br.cesarfit.acesso.Perfil;
import java.time.LocalDateTime;

/**
 * Conta de acesso de um aluno ou professor. Nasce no primeiro acesso, quando a pessoa cria a senha;
 * a senha só é guardada cifrada. A gestão entra com usuário próprio e não tem conta aqui.
 */
public class ContaDeAcesso {
    private Long id;
    private final Perfil perfil;
    private final Long pessoaId;
    private String senhaCifrada;
    private final LocalDateTime criadaEm;
    private LocalDateTime senhaAlteradaEm;

    private ContaDeAcesso(Long id, Perfil perfil, Long pessoaId, String senhaCifrada,
            LocalDateTime criadaEm, LocalDateTime senhaAlteradaEm) {
        this.id = id;
        this.perfil = perfil;
        this.pessoaId = pessoaId;
        this.senhaCifrada = senhaCifrada;
        this.criadaEm = criadaEm;
        this.senhaAlteradaEm = senhaAlteradaEm;
    }

    public static ContaDeAcesso criar(Perfil perfil, Long pessoaId, NovaSenha senha, CifradorDeSenha cifrador,
            LocalDateTime agora) {
        if (perfil != Perfil.ALUNO && perfil != Perfil.PROFESSOR) {
            throw new RegraDeAcessoViolada("Só alunos e professores têm conta de acesso");
        }
        if (pessoaId == null) throw new RegraDeAcessoViolada("Pessoa não informada");
        return new ContaDeAcesso(null, perfil, pessoaId, cifrador.cifrar(senha.valor()), agora, agora);
    }

    public static ContaDeAcesso reconstituir(Long id, Perfil perfil, Long pessoaId, String senhaCifrada,
            LocalDateTime criadaEm, LocalDateTime senhaAlteradaEm) {
        return new ContaDeAcesso(id, perfil, pessoaId, senhaCifrada, criadaEm, senhaAlteradaEm);
    }

    public boolean aceita(String senha, CifradorDeSenha cifrador) {
        return senha != null && !senha.isEmpty() && cifrador.confere(senha, senhaCifrada);
    }

    /** Troca exige a senha atual, e a nova não pode ser igual a ela. */
    public void trocarSenha(String atual, NovaSenha nova, CifradorDeSenha cifrador, LocalDateTime agora) {
        if (!aceita(atual, cifrador)) throw new RegraDeAcessoViolada("Senha atual incorreta");
        if (cifrador.confere(nova.valor(), senhaCifrada)) {
            throw new RegraDeAcessoViolada("A nova senha precisa ser diferente da atual");
        }
        senhaCifrada = cifrador.cifrar(nova.valor());
        senhaAlteradaEm = agora;
    }

    /** Esqueceu a senha: depois de confirmar um dado do cadastro, a pessoa define uma nova sem informar a antiga. */
    public void redefinirSenha(NovaSenha nova, CifradorDeSenha cifrador, LocalDateTime agora) {
        senhaCifrada = cifrador.cifrar(nova.valor());
        senhaAlteradaEm = agora;
    }

    public void identificar(Long id) {
        this.id = id;
    }

    public Long id() { return id; }
    public Perfil perfil() { return perfil; }
    public Long pessoaId() { return pessoaId; }
    public String senhaCifrada() { return senhaCifrada; }
    public LocalDateTime criadaEm() { return criadaEm; }
    public LocalDateTime senhaAlteradaEm() { return senhaAlteradaEm; }
}
