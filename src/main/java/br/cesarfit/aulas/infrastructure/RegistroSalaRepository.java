package br.cesarfit.aulas.infrastructure;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.aulas.domain.Sala;
import br.cesarfit.aulas.domain.SalaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda a sala na tabela genérica `registro` (tipo "sala"). */
@Component
@Transactional(readOnly = true)
public class RegistroSalaRepository implements SalaRepository {
    static final String TIPO = "sala";
    private final Repositorio repositorio;

    public RegistroSalaRepository(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Sala> porId(Long id) {
        if (id == null) return Optional.empty();
        return repositorio.findById(id).filter(r -> TIPO.equals(r.tipo)).map(RegistroSalaRepository::paraDominio);
    }

    @Override
    public List<Sala> todas() {
        return repositorio.findByTipoOrderByIdAsc(TIPO).stream().map(RegistroSalaRepository::paraDominio).toList();
    }

    @Override
    @Transactional
    public Sala salvar(Sala sala) {
        Registro r = sala.id() == null ? new Registro(TIPO, "", 0, null, "REGISTRADO", "")
                : repositorio.findById(sala.id()).orElseThrow();
        r.nome = sala.nome();
        Campos.definir(r.campos, "capacidade", sala.capacidade());
        Campos.definir(r.campos, "local", sala.local());
        sala.identificar(repositorio.save(r).id);
        return sala;
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        repositorio.deleteById(id);
    }

    private static Sala paraDominio(Registro r) {
        Integer capacidade = Campos.inteiro(r.campos, "capacidade");
        return Sala.reconstituir(r.id, r.nome, capacidade == null ? 0 : capacidade,
                Campos.nuloSeVazio(Campos.texto(r.campos, "local")));
    }
}
