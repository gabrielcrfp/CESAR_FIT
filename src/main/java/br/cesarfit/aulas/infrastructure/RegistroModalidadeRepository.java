package br.cesarfit.aulas.infrastructure;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.aulas.domain.Modalidade;
import br.cesarfit.aulas.domain.ModalidadeRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador: guarda a modalidade na tabela genérica `registro` (tipo "modalidade"). */
@Component
@Transactional(readOnly = true)
public class RegistroModalidadeRepository implements ModalidadeRepository {
    static final String TIPO = "modalidade";
    private final Repositorio repositorio;

    public RegistroModalidadeRepository(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Modalidade> porId(Long id) {
        if (id == null) return Optional.empty();
        return repositorio.findById(id).filter(r -> TIPO.equals(r.tipo)).map(RegistroModalidadeRepository::paraDominio);
    }

    @Override
    public List<Modalidade> todas() {
        return repositorio.findByTipoOrderByIdAsc(TIPO).stream().map(RegistroModalidadeRepository::paraDominio).toList();
    }

    @Override
    @Transactional
    public Modalidade salvar(Modalidade modalidade) {
        Registro r = modalidade.id() == null ? new Registro(TIPO, "", 0, null, "REGISTRADO", "")
                : repositorio.findById(modalidade.id()).orElseThrow();
        r.nome = modalidade.nome();
        Campos.definir(r.campos, "descricao", modalidade.descricao());
        Campos.definir(r.campos, "duracao", modalidade.duracaoMinutos());
        modalidade.identificar(repositorio.save(r).id);
        return modalidade;
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        repositorio.deleteById(id);
    }

    private static Modalidade paraDominio(Registro r) {
        return Modalidade.reconstituir(r.id, r.nome, Campos.nuloSeVazio(Campos.texto(r.campos, "descricao")),
                Campos.inteiro(r.campos, "duracao"));
    }
}
