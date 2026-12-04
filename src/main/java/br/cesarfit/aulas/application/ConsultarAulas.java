package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Consultas de Aulas: devolve os dados com nomes e situações já resolvidos para a tela. */
public class ConsultarAulas {
    public record AulaConsultada(Aula aula, String modalidade, String sala, String instrutor, boolean iniciada,
            boolean encerrada, boolean instrutorAtivo) {}

    public record ReservaConsultada(Reserva reserva, Aula aula, int posicaoNaFila, boolean podeCancelar) {}

    private final AulaRepository aulas;
    private final ModalidadeRepository modalidades;
    private final SalaRepository salas;
    private final InstrutoresDasAulas instrutores;
    private final Relogio relogio;

    public ConsultarAulas(AulaRepository aulas, ModalidadeRepository modalidades, SalaRepository salas,
            InstrutoresDasAulas instrutores, Relogio relogio) {
        this.aulas = aulas;
        this.modalidades = modalidades;
        this.salas = salas;
        this.instrutores = instrutores;
        this.relogio = relogio;
    }

    public List<Modalidade> modalidades() {
        return modalidades.todas();
    }

    public List<Sala> salas() {
        return salas.todas();
    }

    public LocalDateTime agora() {
        return relogio.agora();
    }

    public List<AulaConsultada> aulas() {
        LocalDateTime agora = relogio.agora();
        Map<Long, String> nomesModalidade = modalidades.todas().stream()
                .collect(Collectors.toMap(Modalidade::id, Modalidade::nome));
        Map<Long, String> nomesSala = salas.todas().stream().collect(Collectors.toMap(Sala::id, Sala::nome));
        Map<Long, InstrutoresDasAulas.Instrutor> equipe = instrutores.todos().stream()
                .collect(Collectors.toMap(InstrutoresDasAulas.Instrutor::id, Function.identity()));
        return aulas.todas().stream().map(a -> {
            var instrutor = a.instrutorId() == null ? null : equipe.get(a.instrutorId());
            return new AulaConsultada(a, nomesModalidade.get(a.modalidadeId()), nomesSala.get(a.salaId()),
                    instrutor == null ? null : instrutor.nome(), a.iniciada(agora), a.encerrada(agora),
                    a.instrutorId() == null || (instrutor != null && instrutor.ativo()));
        }).toList();
    }

    public List<ReservaConsultada> reservas() {
        LocalDateTime agora = relogio.agora();
        List<ReservaConsultada> resultado = new ArrayList<>();
        for (Aula aula : aulas.todas()) {
            for (Reserva reserva : aula.reservas()) {
                boolean podeCancelar = reserva.ativa() && aula.estado() == EstadoAula.ABERTA && !aula.iniciada(agora)
                        && (!aula.temHorario() || reserva.estado() == EstadoReserva.FILA
                                || !agora.isAfter(aula.inicio().minusMinutes(Aula.PRAZO_CANCELAMENTO_MINUTOS)));
                resultado.add(new ReservaConsultada(reserva, aula,
                        reserva.estado() == EstadoReserva.FILA ? aula.posicaoNaFila(reserva) : 0, podeCancelar));
            }
        }
        resultado.sort(Comparator.comparing((ReservaConsultada r) -> r.reserva().id(),
                Comparator.nullsLast(Comparator.naturalOrder())));
        return resultado;
    }
}
