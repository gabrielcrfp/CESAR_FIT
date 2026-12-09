package br.cesarfit.treino.infrastructure.acl;

import br.cesarfit.Repositorio;
import br.cesarfit.treino.application.AlunosDoTreino;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Camada anticorrupção: traduz o aluno do contexto de Matrículas para o que o Treino precisa. */
@Component
public class MatriculasDoTreinoAcl implements AlunosDoTreino {
    private final Repositorio repositorio;

    public MatriculasDoTreinoAcl(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Aluno> porId(Long id) {
        return repositorio.findById(id).filter(r -> "aluno".equals(r.tipo)).map(r -> new Aluno(r.id, !"INATIVO".equals(r.estado)));
    }
}
