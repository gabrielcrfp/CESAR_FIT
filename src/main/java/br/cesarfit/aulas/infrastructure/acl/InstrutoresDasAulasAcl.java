package br.cesarfit.aulas.infrastructure.acl;

import br.cesarfit.aulas.application.InstrutoresDasAulas;
import br.cesarfit.treino.domain.InstrutorRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Camada anticorrupção: lê os instrutores pelo repositório do contexto de Treino (dono do cadastro)
 * e traduz para o que Aulas precisa: nome, situação e especialidades.
 */
@Component
public class InstrutoresDasAulasAcl implements InstrutoresDasAulas {
    private final InstrutorRepository instrutores;

    public InstrutoresDasAulasAcl(InstrutorRepository instrutores) {
        this.instrutores = instrutores;
    }

    @Override
    public Optional<InstrutoresDasAulas.Instrutor> porId(Long id) {
        return instrutores.porId(id).map(InstrutoresDasAulasAcl::traduzir);
    }

    @Override
    public List<InstrutoresDasAulas.Instrutor> todos() {
        return instrutores.todos().stream().map(InstrutoresDasAulasAcl::traduzir).toList();
    }

    private static InstrutoresDasAulas.Instrutor traduzir(br.cesarfit.treino.domain.Instrutor i) {
        return new InstrutoresDasAulas.Instrutor(i.id(), i.nome(), i.ativo(), Objects.toString(i.especialidade(), ""));
    }
}
