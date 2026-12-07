package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.*;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador: guarda o agregado Ficha nas tabelas `ficha` e `item_prescrito` (JPA).
 * O instrutor e os exercícios são chaves estrangeiras; o aluno, de outro contexto, é referenciado pelo id.
 */
@Component
@Transactional
public class JpaFichaRepository implements FichaRepository {
    private final FichaJpaRepository jpa;
    private final EntityManager em;

    public JpaFichaRepository(FichaJpaRepository jpa, EntityManager em) {
        this.jpa = jpa;
        this.em = em;
    }

    @Override
    public Optional<Ficha> porId(Long id) {
        return id == null ? Optional.empty() : jpa.findById(id).map(JpaFichaRepository::paraDominio);
    }

    @Override
    public List<Ficha> todas() {
        return jpa.findAllByOrderByIdAsc().stream().map(JpaFichaRepository::paraDominio).toList();
    }

    @Override
    public List<Ficha> doAluno(Long alunoId) {
        return jpa.findByAlunoIdOrderByIdAsc(alunoId).stream().map(JpaFichaRepository::paraDominio).toList();
    }

    @Override
    public boolean algumaUsaExercicio(Long exercicioId) {
        return jpa.algumItemComExercicio(exercicioId);
    }

    @Override
    public boolean algumaDoInstrutor(Long instrutorId) {
        return jpa.existsByInstrutor_Id(instrutorId);
    }

    @Override
    public Ficha salvar(Ficha ficha) {
        FichaJpa linha = ficha.id() == null ? new FichaJpa() : jpa.findById(ficha.id()).orElseThrow();
        linha.alunoId = ficha.alunoId();
        linha.titulo = ficha.titulo();
        linha.instrutor = ficha.instrutorId() == null ? null : em.getReference(InstrutorJpa.class, ficha.instrutorId());
        linha.objetivo = ficha.objetivo();
        linha.observacoes = ficha.observacoes();
        Vigencia vigencia = ficha.vigencia();
        linha.inicio = vigencia == null ? null : vigencia.inicio();
        linha.duracao = vigencia == null ? null : vigencia.duracao();
        linha.validade = vigencia == null ? null : vigencia.validade();
        linha.estado = ficha.estado();
        linha.itens.clear();
        for (ItemPrescrito item : ficha.itens()) {
            ItemPrescritoJpa itemJpa = new ItemPrescritoJpa(linha, em.getReference(ExercicioJpa.class, item.exercicioId()));
            itemJpa.divisao = item.divisao();
            itemJpa.series = item.series();
            itemJpa.repeticoes = item.repeticoes() == null ? null : item.repeticoes().toString();
            itemJpa.descansoSegundos = item.descansoSegundos();
            itemJpa.carga = item.carga();
            itemJpa.duracaoMinutos = item.duracaoMinutos();
            itemJpa.observacao = item.observacao();
            linha.itens.add(itemJpa);
        }
        ficha.identificar(jpa.save(linha).id);
        return ficha;
    }

    @Override
    public void excluir(Long id) {
        jpa.deleteById(id);
    }

    private static Ficha paraDominio(FichaJpa linha) {
        linha = (FichaJpa) Hibernate.unproxy(linha);
        List<ItemPrescrito> itens = linha.itens.stream().map(i -> new ItemPrescrito(i.exercicio.getId(), i.divisao,
                i.series, repeticoes(i.repeticoes), i.descansoSegundos, i.carga, i.observacao, i.duracaoMinutos)).toList();
        Vigencia vigencia = linha.inicio == null ? null : new Vigencia(linha.inicio,
                linha.duracao == null ? (linha.validade == null ? Duracao.INDETERMINADA : Duracao.PERSONALIZADA)
                        : linha.duracao, linha.validade);
        return Ficha.reconstituir(linha.id, linha.alunoId, linha.titulo,
                linha.instrutor == null ? null : linha.instrutor.getId(), linha.objetivo, linha.observacoes,
                vigencia, itens, linha.estado);
    }

    private static Repeticoes repeticoes(String texto) {
        try {
            return texto == null ? null : Repeticoes.de(texto);
        } catch (RegraDeTreinoViolada e) {
            return null;
        }
    }
}
