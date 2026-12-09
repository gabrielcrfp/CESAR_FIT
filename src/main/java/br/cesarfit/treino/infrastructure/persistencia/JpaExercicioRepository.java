package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.Demonstracao;
import br.cesarfit.treino.domain.Exercicio;
import br.cesarfit.treino.domain.ExercicioRepository;
import java.util.List;
import java.util.Optional;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda o exercício na tabela `exercicio` com mapeamento objeto-relacional (JPA). */
@Component
@Transactional
public class JpaExercicioRepository implements ExercicioRepository {
    private final ExercicioJpaRepository jpa;

    public JpaExercicioRepository(ExercicioJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Exercicio> porId(Long id) {
        return id == null ? Optional.empty() : jpa.findById(id).map(JpaExercicioRepository::paraDominio);
    }

    @Override
    public List<Exercicio> todos() {
        return jpa.findAllByOrderByIdAsc().stream().map(JpaExercicioRepository::paraDominio).toList();
    }

    @Override
    public Exercicio salvar(Exercicio exercicio) {
        ExercicioJpa linha = exercicio.id() == null ? new ExercicioJpa() : jpa.findById(exercicio.id()).orElseThrow();
        linha.nome = exercicio.nome();
        linha.grupoMuscular = exercicio.grupo();
        linha.equipamentoId = exercicio.equipamentoId();
        linha.detalhes = exercicio.detalhes();
        linha.demonstracao = exercicio.demonstracao() == null ? null : exercicio.demonstracao().caminho();
        exercicio.identificar(jpa.save(linha).id);
        return exercicio;
    }

    @Override
    public void excluir(Long id) {
        jpa.deleteById(id);
    }

    private static Exercicio paraDominio(ExercicioJpa linha) {
        // A linha pode ser um proxy (referência criada pela ficha); os campos só são lidos no objeto real.
        linha = (ExercicioJpa) Hibernate.unproxy(linha);
        return Exercicio.reconstituir(linha.id, linha.nome, linha.grupoMuscular, linha.equipamentoId, linha.detalhes,
                Demonstracao.de(linha.demonstracao));
    }
}
