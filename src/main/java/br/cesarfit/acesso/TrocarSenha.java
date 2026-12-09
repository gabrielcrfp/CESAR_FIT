package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.*;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A própria pessoa troca a senha, informando a atual. */
@Service
public class TrocarSenha {
    private final ContaDeAcessoRepository contas;
    private final CifradorDeSenha cifrador;

    public TrocarSenha(ContaDeAcessoRepository contas, CifradorDeSenha cifrador) {
        this.contas = contas;
        this.cifrador = cifrador;
    }

    @Transactional
    public void executar(Perfil perfil, Long pessoaId, String atual, String nova, String repeticao) {
        ContaDeAcesso conta = contas.daPessoa(perfil, pessoaId)
                .orElseThrow(() -> new RegraDeAcessoViolada("Conta de acesso não encontrada"));
        conta.trocarSenha(atual, NovaSenha.confirmada(nova, repeticao), cifrador, LocalDateTime.now());
        contas.salvar(conta);
    }
}
