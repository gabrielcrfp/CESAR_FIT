package br.cesarfit.aulas.infrastructure.acl;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.aulas.application.InstrutoresDasAulas;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Camada anticorrupção: lê os instrutores cadastrados no contexto de Treino. */
@Component
@Transactional(readOnly = true)
public class InstrutoresDasAulasAcl implements InstrutoresDasAulas {
    private final Repositorio repositorio;

    public InstrutoresDasAulasAcl(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Instrutor> porId(Long id) {
        if (id == null) return Optional.empty();
        return repositorio.findById(id).filter(r -> "instrutor".equals(r.tipo)).map(InstrutoresDasAulasAcl::traduzir);
    }

    @Override
    public List<Instrutor> todos() {
        return repositorio.findByTipoOrderByIdAsc("instrutor").stream().map(InstrutoresDasAulasAcl::traduzir).toList();
    }

    private static Instrutor traduzir(Registro r) {
        return new Instrutor(r.id, r.nome, !"INATIVO".equals(r.estado),
                Objects.toString(r.campos.get("especialidade"), ""));
    }
}
