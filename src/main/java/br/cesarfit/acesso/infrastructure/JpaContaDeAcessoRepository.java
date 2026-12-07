package br.cesarfit.acesso.infrastructure;

import br.cesarfit.acesso.Perfil;
import br.cesarfit.acesso.domain.ContaDeAcesso;
import br.cesarfit.acesso.domain.ContaDeAcessoRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda a conta de acesso na tabela `conta_acesso` (JPA). */
@Component
@Transactional
public class JpaContaDeAcessoRepository implements ContaDeAcessoRepository {
    private final ContaDeAcessoJpaRepository jpa;

    public JpaContaDeAcessoRepository(ContaDeAcessoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<ContaDeAcesso> daPessoa(Perfil perfil, Long pessoaId) {
        return jpa.findByPerfilAndPessoaId(perfil, pessoaId).map(l -> ContaDeAcesso.reconstituir(
                l.id, l.perfil, l.pessoaId, l.senhaCifrada, l.criadaEm, l.senhaAlteradaEm));
    }

    @Override
    public ContaDeAcesso salvar(ContaDeAcesso conta) {
        ContaDeAcessoJpa linha = conta.id() == null ? new ContaDeAcessoJpa() : jpa.findById(conta.id()).orElseThrow();
        linha.perfil = conta.perfil();
        linha.pessoaId = conta.pessoaId();
        linha.senhaCifrada = conta.senhaCifrada();
        linha.criadaEm = conta.criadaEm();
        linha.senhaAlteradaEm = conta.senhaAlteradaEm();
        conta.identificar(jpa.save(linha).id);
        return conta;
    }

    @Override
    public void excluir(ContaDeAcesso conta) {
        if (conta.id() != null) jpa.deleteById(conta.id());
    }
}
