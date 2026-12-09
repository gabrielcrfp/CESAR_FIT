package br.cesarfit.aulas.web;

import br.cesarfit.aulas.application.ConsultarAulas;
import br.cesarfit.aulas.domain.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converte o resultado das consultas no formato de listagem usado pela tela
 * (id, tipo, nome, valor, estado, referencia, detalhe e campos chave-valor).
 */
final class AulasApresentacao {
    record Item(Long id, String tipo, String nome, double valor, String estado, Long referencia, String detalhe,
            Map<String, String> campos) {}

    private AulasApresentacao() {}

    static Item modalidade(Modalidade m) {
        Map<String, String> c = new LinkedHashMap<>();
        definir(c, "descricao", m.descricao());
        definir(c, "duracao", m.duracaoMinutos());
        return new Item(m.id(), "modalidade", m.nome(), 0, "REGISTRADO", null, "", c);
    }

    static Item sala(Sala s) {
        Map<String, String> c = new LinkedHashMap<>();
        definir(c, "capacidade", s.capacidade());
        definir(c, "local", s.local());
        return new Item(s.id(), "sala", s.nome(), 0, "REGISTRADO", null, "", c);
    }

    static Item aula(ConsultarAulas.AulaConsultada consulta) {
        Aula a = consulta.aula();
        Map<String, String> c = new LinkedHashMap<>();
        definir(c, "modalidade", consulta.modalidade());
        definir(c, "salaId", a.salaId());
        definir(c, "sala", consulta.sala());
        definir(c, "instrutorId", a.instrutorId());
        definir(c, "instrutor", consulta.instrutor());
        if (a.temHorario()) {
            definir(c, "data", a.data());
            definir(c, "inicio", a.periodo().inicio());
            definir(c, "fim", a.periodo().fim());
        }
        c.put("confirmadas", String.valueOf(a.confirmadas().size()));
        c.put("fila", String.valueOf(a.fila().size()));
        c.put("vagasLivres", String.valueOf(a.vagasLivres()));
        c.put("presentes", String.valueOf(a.comEstado(EstadoReserva.PRESENTE).size()));
        c.put("faltas", String.valueOf(a.comEstado(EstadoReserva.FALTA).size()));
        c.put("situacao", situacao(consulta));
        c.put("podeFecharChamada", String.valueOf(consulta.podeFecharChamada()));
        if (!consulta.instrutorAtivo()) c.put("instrutorInativo", "true");
        String detalhe = a.temHorario() ? a.descricao() : "Sem data e horário definidos";
        return new Item(a.id(), "aula", a.nome(), a.capacidade(), a.estado().name(), a.modalidadeId(), detalhe, c);
    }

    static Item reserva(ConsultarAulas.ReservaConsultada consulta) {
        Reserva r = consulta.reserva();
        Aula a = consulta.aula();
        Map<String, String> c = new LinkedHashMap<>();
        definir(c, "alunoId", r.alunoId());
        definir(c, "aula", a.nome());
        definir(c, "criadaEm", r.criadaEm());
        definir(c, "motivoCancelamento", r.motivoCancelamento());
        if (consulta.posicaoNaFila() > 0) c.put("posicaoFila", String.valueOf(consulta.posicaoNaFila()));
        c.put("podeCancelar", String.valueOf(consulta.podeCancelar()));
        c.put("podeRegistrarPresenca", String.valueOf(consulta.podeRegistrarPresenca()));
        return new Item(r.id(), "reserva", r.nomeAluno(), 0, r.estado().name(), a.id(), String.valueOf(r.alunoId()), c);
    }

    /**
     * ABERTA, LOTADA, EM_ANDAMENTO, ENCERRADA (terminou e a chamada ainda está aberta), REALIZADA ou CANCELADA:
     * como a tela deve mostrar a aula agora.
     */
    private static String situacao(ConsultarAulas.AulaConsultada consulta) {
        Aula a = consulta.aula();
        if (a.estado() == EstadoAula.CANCELADA) return "CANCELADA";
        if (a.estado() == EstadoAula.REALIZADA) return "REALIZADA";
        if (consulta.encerrada()) return "ENCERRADA";
        if (consulta.iniciada()) return "EM_ANDAMENTO";
        return a.vagasLivres() == 0 ? "LOTADA" : "ABERTA";
    }

    private static void definir(Map<String, String> campos, String chave, Object valor) {
        if (valor != null && !valor.toString().isBlank()) campos.put(chave, valor.toString());
    }
}
