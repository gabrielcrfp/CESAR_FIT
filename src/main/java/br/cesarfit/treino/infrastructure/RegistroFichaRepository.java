package br.cesarfit.treino.infrastructure;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.domain.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Component;

/**
 * Adaptador: guarda a ficha na tabela genérica `registro` (tipo "ficha"), mantendo o formato de campos
 * que a tela já lê (exercicioIds, divisao_ID, series_ID…).
 */
@Component
public class RegistroFichaRepository implements FichaRepository {
    static final String TIPO = "ficha";
    private final Repositorio repositorio;

    public RegistroFichaRepository(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Ficha> porId(Long id) {
        return repositorio.findById(id).filter(r -> TIPO.equals(r.tipo)).map(this::paraDominio);
    }

    @Override
    public List<Ficha> todas() {
        return repositorio.findByTipoOrderByIdAsc(TIPO).stream().map(this::paraDominio).toList();
    }

    @Override
    public List<Ficha> doAluno(Long alunoId) {
        return repositorio.findByTipoAndReferenciaOrderByIdAsc(TIPO, alunoId).stream().map(this::paraDominio).toList();
    }

    @Override
    public boolean algumaUsaExercicio(Long exercicioId) {
        String id = String.valueOf(exercicioId);
        return repositorio.findByTipoOrderByIdAsc(TIPO).stream()
                .anyMatch(r -> Arrays.asList(Campos.texto(r.campos, "exercicioIds").split(",")).contains(id));
    }

    @Override
    public boolean algumaDoInstrutor(Long instrutorId) {
        return repositorio.findByTipoOrderByIdAsc(TIPO).stream()
                .anyMatch(r -> String.valueOf(instrutorId).equals(r.campos.get("instrutorId")));
    }

    @Override
    public Ficha salvar(Ficha ficha) {
        Registro r = ficha.id() == null ? new Registro(TIPO, "", 0, ficha.alunoId(), "", "")
                : repositorio.findById(ficha.id()).orElseThrow();
        r.nome = ficha.titulo();
        r.referencia = ficha.alunoId();
        r.estado = ficha.estado().name();
        r.detalhe = ficha.resumo();
        Map<String, String> c = r.campos;
        c.clear();
        Campos.definir(c, "instrutorId", ficha.instrutorId());
        Campos.definir(c, "objetivo", ficha.objetivo() == null ? null : ficha.objetivo().rotulo());
        Campos.definir(c, "observacoes", ficha.observacoes());
        Vigencia vigencia = ficha.vigencia();
        if (vigencia != null) {
            Campos.definir(c, "inicio", vigencia.inicio());
            Campos.definir(c, "duracao", vigencia.duracao().codigo());
            Campos.definir(c, "validade", vigencia.validade());
        }
        List<String> ids = new ArrayList<>();
        for (ItemPrescrito item : ficha.itens()) {
            Long id = item.exercicioId();
            ids.add(String.valueOf(id));
            Campos.definir(c, "divisao_" + id, item.divisao());
            Campos.definir(c, "series_" + id, item.series());
            Campos.definir(c, "repeticoes_" + id, item.repeticoes());
            Campos.definir(c, "descansoSegundos_" + id, item.descansoSegundos());
            Campos.definir(c, "carga_" + id, Campos.numero(item.carga()));
            Campos.definir(c, "obs_" + id, item.observacao());
        }
        Campos.definir(c, "exercicioIds", String.join(",", ids));
        Campos.definir(c, "justificativaNivel", ficha.justificativaNivel());
        ficha.identificar(repositorio.save(r).id);
        return ficha;
    }

    @Override
    public void excluir(Long id) {
        // Remove junto execuções legadas (funcionalidade antiga) que apontavam para a ficha.
        repositorio.findByTipoAndReferenciaOrderByIdAsc("execucao", id).forEach(repositorio::delete);
        repositorio.deleteById(id);
    }

    private Ficha paraDominio(Registro r) {
        Map<String, String> c = r.campos;
        List<ItemPrescrito> itens = new ArrayList<>();
        for (String texto : Campos.texto(c, "exercicioIds").split(",")) {
            Long id;
            try {
                id = Long.valueOf(texto.trim());
            } catch (NumberFormatException e) {
                continue;
            }
            itens.add(new ItemPrescrito(id, divisao(Campos.texto(c, "divisao_" + id)), Campos.inteiro(c, "series_" + id),
                    repeticoes(Campos.texto(c, "repeticoes_" + id)), Campos.inteiro(c, "descansoSegundos_" + id),
                    Campos.decimal(c, "carga_" + id), Campos.nuloSeVazio(Campos.texto(c, "obs_" + id))));
        }
        return Ficha.reconstituir(r.id, r.referencia, r.nome, Campos.id(c, "instrutorId"),
                Objetivo.de(Campos.texto(c, "objetivo")).orElse(null),
                Campos.nuloSeVazio(Campos.texto(c, "observacoes")), vigencia(c), itens,
                Campos.nuloSeVazio(Campos.texto(c, "justificativaNivel")),
                "SUBSTITUIDA".equals(r.estado) ? EstadoFicha.SUBSTITUIDA : EstadoFicha.VIGENTE);
    }

    private static Vigencia vigencia(Map<String, String> c) {
        LocalDate inicio = Campos.data(c, "inicio");
        if (inicio == null) return null;
        LocalDate validade = Campos.data(c, "validade");
        Duracao duracao;
        try {
            duracao = Campos.texto(c, "duracao").isEmpty()
                    ? (validade == null ? Duracao.INDETERMINADA : Duracao.PERSONALIZADA)
                    : Duracao.de(Campos.texto(c, "duracao"));
        } catch (RegraDeTreinoViolada e) {
            duracao = Duracao.PERSONALIZADA;
        }
        return new Vigencia(inicio, duracao, validade);
    }

    private static Divisao divisao(String texto) {
        try {
            return Divisao.de(texto);
        } catch (RegraDeTreinoViolada e) {
            return Divisao.A;
        }
    }

    private static Repeticoes repeticoes(String texto) {
        try {
            return Repeticoes.de(texto);
        } catch (RegraDeTreinoViolada e) {
            return null;
        }
    }
}
