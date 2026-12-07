package br.cesarfit.aulas.infrastructure;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.aulas.domain.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador do agregado Aula sobre a tabela genérica `registro`:
 * a aula é o tipo "aula" (valor = capacidade, referencia = modalidade) e cada reserva é um
 * registro do tipo "reserva" (referencia = aula, detalhe = id do aluno, como já era antes).
 */
@Component
@Transactional(readOnly = true)
public class RegistroAulaRepository implements AulaRepository {
    static final String TIPO_AULA = "aula";
    static final String TIPO_RESERVA = "reserva";
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");

    private final Repositorio repositorio;

    public RegistroAulaRepository(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Optional<Aula> porId(Long id) {
        if (id == null) return Optional.empty();
        return repositorio.findById(id).filter(r -> TIPO_AULA.equals(r.tipo))
                .map(r -> paraDominio(r, repositorio.findByTipoAndReferenciaOrderByIdAsc(TIPO_RESERVA, r.id)));
    }

    @Override
    public Optional<Aula> daReserva(Long reservaId) {
        if (reservaId == null) return Optional.empty();
        return repositorio.findById(reservaId).filter(r -> TIPO_RESERVA.equals(r.tipo))
                .flatMap(r -> porId(r.referencia));
    }

    @Override
    public List<Aula> todas() {
        Map<Long, List<Registro>> reservasPorAula = new HashMap<>();
        for (Registro reserva : repositorio.findByTipoOrderByIdAsc(TIPO_RESERVA)) {
            reservasPorAula.computeIfAbsent(reserva.referencia, k -> new ArrayList<>()).add(reserva);
        }
        return repositorio.findByTipoOrderByIdAsc(TIPO_AULA).stream()
                .map(r -> paraDominio(r, reservasPorAula.getOrDefault(r.id, List.of()))).toList();
    }

    @Override
    public List<Aula> doDia(LocalDate data) {
        if (data == null) return List.of();
        return todas().stream().filter(a -> data.equals(a.data())).toList();
    }

    @Override
    @Transactional
    public Aula salvar(Aula aula) {
        Registro r = aula.id() == null ? new Registro(TIPO_AULA, "", 0, null, "ABERTA", "")
                : repositorio.findById(aula.id()).orElseThrow();
        r.nome = aula.nome();
        r.valor = aula.capacidade();
        r.referencia = aula.modalidadeId();
        r.estado = aula.estado().name();
        Campos.definir(r.campos, "salaId", aula.salaId());
        Campos.definir(r.campos, "instrutorId", aula.instrutorId());
        if (aula.temHorario()) {
            Campos.definir(r.campos, "data", aula.data());
            Campos.definir(r.campos, "inicio", aula.periodo().inicio());
            Campos.definir(r.campos, "fim", aula.periodo().fim());
            r.detalhe = DIA.format(aula.data()) + " " + aula.periodo();
        }
        aula.identificar(repositorio.save(r).id);
        for (Reserva reserva : aula.reservas()) salvarReserva(aula.id(), reserva);
        return aula;
    }

    private void salvarReserva(Long aulaId, Reserva reserva) {
        Registro r = reserva.id() == null ? new Registro(TIPO_RESERVA, "", 0, aulaId, "", "")
                : repositorio.findById(reserva.id()).orElseThrow();
        r.nome = reserva.nomeAluno();
        r.referencia = aulaId;
        r.estado = reserva.estado().name();
        r.detalhe = String.valueOf(reserva.alunoId());
        Campos.definir(r.campos, "alunoId", reserva.alunoId());
        Campos.definir(r.campos, "criadaEm", reserva.criadaEm());
        Campos.definir(r.campos, "motivoCancelamento", reserva.motivoCancelamento());
        reserva.identificar(repositorio.save(r).id);
    }

    private static Aula paraDominio(Registro r, List<Registro> reservas) {
        LocalDate data = Campos.data(r.campos, "data");
        PeriodoAula periodo;
        try {
            var inicio = Campos.hora(r.campos, "inicio");
            var fim = Campos.hora(r.campos, "fim");
            periodo = inicio == null || fim == null ? null : new PeriodoAula(inicio, fim);
        } catch (RegraDeAulaViolada e) {
            periodo = null;
        }
        EstadoAula estado = "CANCELADA".equals(r.estado) ? EstadoAula.CANCELADA
                : "REALIZADA".equals(r.estado) ? EstadoAula.REALIZADA : EstadoAula.ABERTA;
        List<Reserva> doDominio = reservas.stream().map(RegistroAulaRepository::reserva).filter(Objects::nonNull).toList();
        return Aula.reconstituir(r.id, r.nome, r.referencia, Campos.id(r.campos, "salaId"),
                Campos.id(r.campos, "instrutorId"), data, periodo, (int) r.valor, estado, doDominio);
    }

    private static Reserva reserva(Registro r) {
        Long alunoId = Optional.ofNullable(Campos.id(r.campos, "alunoId")).orElse(Campos.id(r.detalhe));
        if (alunoId == null) return null;
        EstadoReserva estado;
        try {
            estado = EstadoReserva.valueOf(r.estado);
        } catch (RuntimeException e) {
            estado = EstadoReserva.CANCELADA;
        }
        return Reserva.reconstituir(r.id, alunoId, r.nome, estado, Campos.instante(r.campos, "criadaEm"),
                Campos.nuloSeVazio(Campos.texto(r.campos, "motivoCancelamento")));
    }
}
