package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.ExercicioSolicitado;
import br.cesarfit.treino.domain.SolicitacaoDeFicha;
import br.cesarfit.treino.domain.SolicitacaoDeFichaRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda os pedidos de ficha em `solicitacao_ficha` e `exercicio_solicitado` (JPA). */
@Component
@Transactional
public class JpaSolicitacaoDeFichaRepository implements SolicitacaoDeFichaRepository {
    private final SolicitacaoDeFichaJpaRepository jpa;
    private final EntityManager em;

    public JpaSolicitacaoDeFichaRepository(SolicitacaoDeFichaJpaRepository jpa, EntityManager em) {
        this.jpa = jpa;
        this.em = em;
    }

    @Override
    public Optional<SolicitacaoDeFicha> porId(Long id) {
        return id == null ? Optional.empty() : jpa.findById(id).map(JpaSolicitacaoDeFichaRepository::paraDominio);
    }

    @Override
    public List<SolicitacaoDeFicha> doAluno(Long alunoId) {
        return jpa.findByAlunoIdOrderByIdDesc(alunoId).stream().map(JpaSolicitacaoDeFichaRepository::paraDominio).toList();
    }

    @Override
    public List<SolicitacaoDeFicha> todas() {
        return jpa.findAllByOrderByIdDesc().stream().map(JpaSolicitacaoDeFichaRepository::paraDominio).toList();
    }

    @Override
    public boolean existemParaInstrutor(Long instrutorId) {
        return jpa.existsByInstrutor_Id(instrutorId);
    }

    @Override
    public SolicitacaoDeFicha salvar(SolicitacaoDeFicha s) {
        SolicitacaoDeFichaJpa linha = s.id() == null ? new SolicitacaoDeFichaJpa() : jpa.findById(s.id()).orElseThrow();
        if (s.id() == null) {
            linha.alunoId = s.alunoId();
            linha.instrutor = em.getReference(InstrutorJpa.class, s.instrutorId());
            linha.objetivo = s.objetivo();
            linha.mensagem = s.mensagem();
            linha.criadaEm = s.criadaEm();
            for (ExercicioSolicitado e : s.exercicios()) linha.exercicios.add(new ExercicioSolicitadoJpa(e.exercicioId(), e.divisao()));
        }
        linha.estado = s.estado();
        linha.respondidaEm = s.respondidaEm();
        linha.resposta = s.resposta();
        linha.fichaId = s.fichaId();
        s.identificar(jpa.save(linha).id);
        return s;
    }

    private static SolicitacaoDeFicha paraDominio(SolicitacaoDeFichaJpa l) {
        return SolicitacaoDeFicha.reconstituir(l.id, l.alunoId, l.instrutor.getId(), l.objetivo,
                l.exercicios.stream().map(e -> new ExercicioSolicitado(e.exercicioId, e.divisao)).toList(), l.mensagem,
                l.criadaEm, l.estado, l.respondidaEm, l.resposta, l.fichaId);
    }
}
