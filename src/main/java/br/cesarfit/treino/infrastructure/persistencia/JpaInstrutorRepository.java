package br.cesarfit.treino.infrastructure.persistencia;

import br.cesarfit.treino.domain.*;
import java.util.List;
import java.util.Optional;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda o instrutor na tabela `instrutor` com mapeamento objeto-relacional (JPA). */
@Component
@Transactional
public class JpaInstrutorRepository implements InstrutorRepository {
    private final InstrutorJpaRepository jpa;

    public JpaInstrutorRepository(InstrutorJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Instrutor> porId(Long id) {
        return id == null ? Optional.empty() : jpa.findById(id).map(JpaInstrutorRepository::paraDominio);
    }

    @Override
    public List<Instrutor> todos() {
        return jpa.findAllByOrderByIdAsc().stream().map(JpaInstrutorRepository::paraDominio).toList();
    }

    @Override
    public Instrutor salvar(Instrutor instrutor) {
        InstrutorJpa linha = instrutor.id() == null ? new InstrutorJpa() : jpa.findById(instrutor.id()).orElseThrow();
        linha.nome = instrutor.nome();
        linha.cref = instrutor.cref() == null ? null : instrutor.cref().valor();
        linha.especialidade = instrutor.especialidade();
        linha.telefone = instrutor.telefone();
        linha.ativo = instrutor.ativo();
        instrutor.identificar(jpa.save(linha).id);
        return instrutor;
    }

    @Override
    public void excluir(Long id) {
        jpa.deleteById(id);
    }

    private static Instrutor paraDominio(InstrutorJpa linha) {
        // A linha pode ser um proxy (referência criada pela ficha); os campos só são lidos no objeto real.
        linha = (InstrutorJpa) Hibernate.unproxy(linha);
        Cref cref;
        try {
            cref = linha.cref == null ? null : new Cref(linha.cref);
        } catch (RegraDeTreinoViolada e) {
            cref = null;
        }
        return Instrutor.reconstituir(linha.id, linha.nome, cref, linha.especialidade, linha.telefone, linha.ativo);
    }
}
