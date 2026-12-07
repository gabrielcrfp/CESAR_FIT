package br.cesarfit.acesso.domain;

import br.cesarfit.acesso.Perfil;
import java.util.Optional;

public interface ContaDeAcessoRepository {
    Optional<ContaDeAcesso> daPessoa(Perfil perfil, Long pessoaId);

    ContaDeAcesso salvar(ContaDeAcesso conta);

    void excluir(ContaDeAcesso conta);
}
