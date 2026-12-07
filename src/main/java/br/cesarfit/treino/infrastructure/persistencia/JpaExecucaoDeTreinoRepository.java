package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.CargaRealizada;
import br.cesarfit.treino.domain.ExecucaoDeTreino;
import br.cesarfit.treino.domain.ExecucaoDeTreinoRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda os treinos registrados em `execucao_treino` e `carga_realizada` (JPA). */
@Component
@Transactional
public class JpaExecucaoDeTreinoRepository implements ExecucaoDeTreinoRepository {
    private final ExecucaoDeTreinoJpaRepository jpa;
    private final EntityManager em;

    public JpaExecucaoDeTreinoRepository(ExecucaoDeTreinoJpaRepository jpa, EntityManager em) {
        this.jpa = jpa;
        this.em = em;
    }

    @Override
    public Optional<ExecucaoDeTreino> porId(Long id) {
        return id == null ? Optional.empty() : jpa.findById(id).map(JpaExecucaoDeTreinoRepository::paraDominio);
    }

    @Override
    public List<ExecucaoDeTreino> doAluno(Long alunoId) {
        return jpa.findByAlunoIdOrderByDataDescIdDesc(alunoId).stream().map(JpaExecucaoDeTreinoRepository::paraDominio).toList();
    }

    @Override
    public boolean existemParaFicha(Long fichaId) {
        return jpa.existsByFicha_Id(fichaId);
    }

    @Override
    public ExecucaoDeTreino salvar(ExecucaoDeTreino e) {
        ExecucaoDeTreinoJpa linha = new ExecucaoDeTreinoJpa();
        linha.alunoId = e.alunoId();
        linha.ficha = em.getReference(FichaJpa.class, e.fichaId());
        linha.divisao = e.divisao();
        linha.data = e.data();
        linha.registradaEm = e.registradaEm();
        linha.observacao = e.observacao();
        for (CargaRealizada c : e.cargas()) linha.cargas.add(new CargaRealizadaJpa(c.exercicioId(), c.carga()));
        e.identificar(jpa.save(linha).id);
        return e;
    }

    @Override
    public void excluir(Long id) {
        jpa.deleteById(id);
    }

    private static ExecucaoDeTreino paraDominio(ExecucaoDeTreinoJpa l) {
        return ExecucaoDeTreino.reconstituir(l.id, l.alunoId, l.ficha.getId(), l.divisao, l.data, l.registradaEm,
                l.cargas.stream().map(c -> new CargaRealizada(c.exercicioId, c.carga)).toList(), l.observacao);
    }
}
