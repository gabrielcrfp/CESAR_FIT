package br.cesarfit.treino.infrastructure;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.domain.*;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Adaptador: guarda o exercício na tabela genérica `registro` (tipo "exercicio"). */
@Component
public class RegistroExercicioRepository implements ExercicioRepository {
    static final String TIPO = "exercicio";
    private final Repositorio repositorio;

    public RegistroExercicioRepository(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Exercicio> porId(Long id) {
        return repositorio.findById(id).filter(r -> TIPO.equals(r.tipo)).map(this::paraDominio);
    }

    @Override
    public List<Exercicio> todos() {
        return repositorio.findByTipoOrderByIdAsc(TIPO).stream().map(this::paraDominio).toList();
    }

    @Override
    public Exercicio salvar(Exercicio exercicio) {
        Registro r = exercicio.id() == null ? new Registro(TIPO, "", 0, null, "REGISTRADO", "")
                : repositorio.findById(exercicio.id()).orElseThrow();
        r.nome = exercicio.nome();
        r.detalhe = exercicio.detalhes() == null ? "" : exercicio.detalhes();
        Campos.definir(r.campos, "musculo", exercicio.grupo() == null ? null : exercicio.grupo().rotulo());
        Campos.definir(r.campos, "nivel", exercicio.nivel() == null ? null : exercicio.nivel().rotulo());
        Campos.definir(r.campos, "equipamentoId", exercicio.equipamentoId());
        exercicio.identificar(repositorio.save(r).id);
        return exercicio;
    }

    @Override
    public void excluir(Long id) {
        repositorio.deleteById(id);
    }

    private Exercicio paraDominio(Registro r) {
        String nivel = Campos.texto(r.campos, "nivel");
        return Exercicio.reconstituir(r.id, r.nome,
                GrupoMuscular.de(Campos.texto(r.campos, "musculo")).orElse(null),
                nivel.isEmpty() ? Nivel.INICIANTE : Nivel.de(nivel).orElse(null),
                Campos.id(r.campos, "equipamentoId"), Campos.nuloSeVazio(r.detalhe));
    }
}
