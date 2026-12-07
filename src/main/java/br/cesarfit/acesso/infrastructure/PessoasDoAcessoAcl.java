package br.cesarfit.acesso.infrastructure;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.acesso.Perfil;
import br.cesarfit.acesso.PessoasDoAcesso;
import br.cesarfit.treino.domain.Cref;
import br.cesarfit.treino.domain.Instrutor;
import br.cesarfit.treino.domain.InstrutorRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Camada anticorrupção: traduz o aluno de Matrículas e o instrutor do Treino para a pessoa do Acesso. */
@Component
@Transactional(readOnly = true)
public class PessoasDoAcessoAcl implements PessoasDoAcesso {
    private final Repositorio repositorio;
    private final InstrutorRepository instrutores;

    public PessoasDoAcessoAcl(Repositorio repositorio, InstrutorRepository instrutores) {
        this.repositorio = repositorio;
        this.instrutores = instrutores;
    }

    @Override
    public Optional<Pessoa> alunoPorCpf(String cpf) {
        return repositorio.findByTipoOrderByIdAsc("aluno").stream()
                .filter(r -> cpf.equals(r.campos.get("cpf"))).findFirst().map(PessoasDoAcessoAcl::aluno);
    }

    @Override
    public Optional<Pessoa> professorPorCref(String cref) {
        Cref procurado = new Cref(cref);
        return instrutores.todos().stream()
                .filter(i -> i.cref() != null && i.cref().equals(procurado)).findFirst().map(PessoasDoAcessoAcl::professor);
    }

    @Override
    public Optional<Pessoa> porId(Perfil perfil, Long id) {
        if (perfil == Perfil.ALUNO) {
            return repositorio.findById(id).filter(r -> "aluno".equals(r.tipo)).map(PessoasDoAcessoAcl::aluno);
        }
        if (perfil == Perfil.PROFESSOR) return instrutores.porId(id).map(PessoasDoAcessoAcl::professor);
        return Optional.empty();
    }

    private static Pessoa aluno(Registro r) {
        return new Pessoa(Perfil.ALUNO, r.id, r.nome, !"INATIVO".equals(r.estado), r.campos.get("nascimento"));
    }

    private static Pessoa professor(Instrutor i) {
        return new Pessoa(Perfil.PROFESSOR, i.id(), i.nome(), i.ativo(), i.telefone());
    }
}
