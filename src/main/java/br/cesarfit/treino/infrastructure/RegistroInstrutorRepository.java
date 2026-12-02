package br.cesarfit.treino.infrastructure;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.domain.*;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Adaptador: guarda o instrutor na tabela genérica `registro` (tipo "instrutor"). */
@Component
public class RegistroInstrutorRepository implements InstrutorRepository {
    static final String TIPO = "instrutor";
    private final Repositorio repositorio;

    public RegistroInstrutorRepository(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Instrutor> porId(Long id) {
        return repositorio.findById(id).filter(r -> TIPO.equals(r.tipo)).map(this::paraDominio);
    }

    @Override
    public List<Instrutor> todos() {
        return repositorio.findByTipoOrderByIdAsc(TIPO).stream().map(this::paraDominio).toList();
    }

    @Override
    public Instrutor salvar(Instrutor instrutor) {
        Registro r = instrutor.id() == null ? new Registro(TIPO, "", 0, null, "ATIVO", "")
                : repositorio.findById(instrutor.id()).orElseThrow();
        String situacao = instrutor.ativo() ? "ATIVO" : "INATIVO";
        r.nome = instrutor.nome();
        r.estado = situacao;
        Campos.definir(r.campos, "cref", instrutor.cref().valor());
        Campos.definir(r.campos, "especialidade", instrutor.especialidade());
        Campos.definir(r.campos, "telefone", instrutor.telefone());
        Campos.definir(r.campos, "situacao", situacao);
        instrutor.identificar(repositorio.save(r).id);
        return instrutor;
    }

    @Override
    public void excluir(Long id) {
        repositorio.deleteById(id);
    }

    private Instrutor paraDominio(Registro r) {
        Cref cref;
        try {
            cref = new Cref(Campos.texto(r.campos, "cref"));
        } catch (RegraDeTreinoViolada e) {
            cref = null;
        }
        return Instrutor.reconstituir(r.id, r.nome, cref, Campos.nuloSeVazio(Campos.texto(r.campos, "especialidade")),
                Campos.nuloSeVazio(Campos.texto(r.campos, "telefone")), !"INATIVO".equals(r.estado));
    }
}
