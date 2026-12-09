package br.cesarfit.aulas.web;

import br.cesarfit.aulas.application.*;
import br.cesarfit.aulas.domain.Reserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Endpoints de Aulas coletivas. Recebe o formulário da tela e o traduz em comandos dos casos de uso. */
@RestController
@RequestMapping("/api/aulas")
public class AulasController {
    /** Formato enviado pela tela: campos extras ficam em um mapa chave-valor. */
    public record Pedido(String nome, String valor, Long referencia, String detalhes, Map<String, String> campos) {
        String campo(String chave) {
            return campos == null ? "" : Objects.toString(campos.get(chave), "").trim();
        }
    }

    public record Resposta(Long id, String estado, String mensagem) {}

    private final SalvarModalidade salvarModalidade;
    private final ExcluirModalidade excluirModalidade;
    private final SalvarSala salvarSala;
    private final ExcluirSala excluirSala;
    private final AgendarAula agendarAula;
    private final CancelarAula cancelarAula;
    private final ReservarVaga reservarVaga;
    private final CancelarReserva cancelarReserva;
    private final ConsultarAulas consultar;
    private final RegistrarPresenca registrarPresenca;
    private final FecharChamada fecharChamada;

    public AulasController(SalvarModalidade salvarModalidade, ExcluirModalidade excluirModalidade,
            SalvarSala salvarSala, ExcluirSala excluirSala, AgendarAula agendarAula, CancelarAula cancelarAula,
            ReservarVaga reservarVaga, CancelarReserva cancelarReserva, ConsultarAulas consultar,
            RegistrarPresenca registrarPresenca, FecharChamada fecharChamada) {
        this.salvarModalidade = salvarModalidade;
        this.excluirModalidade = excluirModalidade;
        this.salvarSala = salvarSala;
        this.excluirSala = excluirSala;
        this.agendarAula = agendarAula;
        this.cancelarAula = cancelarAula;
        this.reservarVaga = reservarVaga;
        this.cancelarReserva = cancelarReserva;
        this.consultar = consultar;
        this.registrarPresenca = registrarPresenca;
        this.fecharChamada = fecharChamada;
    }

    @GetMapping("/modalidades")
    public List<AulasApresentacao.Item> listarModalidades() {
        return consultar.modalidades().stream().map(AulasApresentacao::modalidade).toList();
    }

    @GetMapping("/salas")
    public List<AulasApresentacao.Item> listarSalas() {
        return consultar.salas().stream().map(AulasApresentacao::sala).toList();
    }

    @GetMapping("/aulas")
    public List<AulasApresentacao.Item> listarAulas() {
        return consultar.aulas().stream().map(AulasApresentacao::aula).toList();
    }

    @GetMapping("/reservas")
    public List<AulasApresentacao.Item> listarReservas() {
        return consultar.reservas().stream().map(AulasApresentacao::reserva).toList();
    }

    @PostMapping("/modalidades")
    public Resposta cadastrarModalidade(@RequestBody Pedido p) {
        var m = salvarModalidade.executar(null, modalidade(p));
        return new Resposta(m.id(), "REGISTRADO", "Modalidade cadastrada: " + m.nome() + ".");
    }

    @PutMapping("/modalidades/{id}")
    public Resposta alterarModalidade(@PathVariable Long id, @RequestBody Pedido p) {
        var m = salvarModalidade.executar(id, modalidade(p));
        return new Resposta(m.id(), "REGISTRADO", "Modalidade atualizada: " + m.nome() + ".");
    }

    @DeleteMapping("/modalidades/{id}")
    public void excluirModalidade(@PathVariable Long id) {
        excluirModalidade.executar(id);
    }

    @PostMapping("/salas")
    public Resposta cadastrarSala(@RequestBody Pedido p) {
        var s = salvarSala.executar(null, sala(p));
        return new Resposta(s.id(), "REGISTRADO", "Sala cadastrada: " + s.nome() + ".");
    }

    @PutMapping("/salas/{id}")
    public Resposta alterarSala(@PathVariable Long id, @RequestBody Pedido p) {
        var s = salvarSala.executar(id, sala(p));
        return new Resposta(s.id(), "REGISTRADO", "Sala atualizada: " + s.nome() + ".");
    }

    @DeleteMapping("/salas/{id}")
    public void excluirSala(@PathVariable Long id) {
        excluirSala.executar(id);
    }

    @PostMapping("/aulas")
    public Resposta agendar(@RequestBody Pedido p) {
        var a = agendarAula.executar(null, aula(p));
        return new Resposta(a.id(), a.estado().name(), "Aula " + a.descricao() + " agendada com " + a.capacidade()
                + " vagas.");
    }

    @PutMapping("/aulas/{id}")
    public Resposta alterarAula(@PathVariable Long id, @RequestBody Pedido p) {
        var a = agendarAula.executar(id, aula(p));
        return new Resposta(a.id(), a.estado().name(), "Aula " + a.descricao() + " atualizada.");
    }

    @PostMapping("/aulas/{id}/cancelamento")
    public Resposta cancelarAula(@PathVariable Long id) {
        var r = cancelarAula.executar(id);
        String reservas = r.reservasCanceladas() == 0 ? "" : r.reservasCanceladas() == 1
                ? " 1 reserva foi cancelada junto." : " " + r.reservasCanceladas() + " reservas foram canceladas junto.";
        return new Resposta(r.aula().id(), r.aula().estado().name(), "Aula " + r.aula().nome() + " cancelada." + reservas);
    }

    /** Reserva: referencia = aula, campos.alunoId (ou detalhes) = aluno. */
    @PostMapping("/reservas")
    public Resposta reservar(@RequestBody Pedido p) {
        Long alunoId = id(p.campo("alunoId"));
        if (alunoId == null) alunoId = id(p.detalhes());
        var r = reservarVaga.executar(p.referencia(), alunoId);
        Reserva reserva = r.reserva();
        String mensagem = r.posicaoNaFila() == 0
                ? "Vaga confirmada para " + reserva.nomeAluno() + " em " + r.aula().nome() + "."
                : r.aula().nome() + " está lotada: " + reserva.nomeAluno() + " entrou na fila de espera (posição "
                        + r.posicaoNaFila() + ").";
        return new Resposta(reserva.id(), reserva.estado().name(), mensagem);
    }

    @PostMapping("/reservas/{id}/cancelamento")
    public Resposta cancelarReserva(@PathVariable Long id) {
        var r = cancelarReserva.executar(id);
        String mensagem = "Reserva de " + r.cancelada().nomeAluno() + " cancelada."
                + r.promovida().map(p -> " " + p.nomeAluno() + " saiu da fila e ficou com a vaga.").orElse("");
        return new Resposta(r.cancelada().id(), r.cancelada().estado().name(), mensagem);
    }

    /** Check-in do aluno na aula. */
    @PostMapping("/reservas/{id}/presenca")
    public Resposta registrarPresenca(@PathVariable Long id) {
        var r = registrarPresenca.executar(id);
        return new Resposta(r.reserva().id(), r.reserva().estado().name(),
                "Presença de " + r.reserva().nomeAluno() + " registrada em " + r.aula().nome() + ".");
    }

    /** Fecha a chamada: quem tinha vaga e não fez check-in fica com falta. */
    @PostMapping("/aulas/{id}/chamada")
    public Resposta fecharChamada(@PathVariable Long id) {
        var r = fecharChamada.executar(id);
        return new Resposta(r.aula().id(), r.aula().estado().name(), "Chamada de " + r.aula().nome() + " fechada: "
                + r.presentes() + (r.presentes() == 1 ? " presente" : " presentes") + " e " + r.faltas()
                + (r.faltas() == 1 ? " falta." : " faltas."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> erro(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", String.valueOf(e.getMessage())));
    }

    private static ModalidadeComando modalidade(Pedido p) {
        return new ModalidadeComando(p.nome(), p.campo("descricao"), p.campo("duracao"));
    }

    private static SalaComando sala(Pedido p) {
        return new SalaComando(p.nome(), p.campo("capacidade"), p.campo("local"));
    }

    private static AulaComando aula(Pedido p) {
        String capacidade = p.campo("capacidade").isEmpty() ? Objects.toString(p.valor(), "") : p.campo("capacidade");
        return new AulaComando(p.nome(), p.referencia(), id(p.campo("salaId")), id(p.campo("instrutorId")),
                data(p.campo("data")), hora(p.campo("inicio")), hora(p.campo("fim")), capacidade);
    }

    private static Long id(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : Long.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static LocalDate data(String texto) {
        try {
            return texto.isBlank() ? null : LocalDate.parse(texto);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Data da aula inválida");
        }
    }

    private static LocalTime hora(String texto) {
        try {
            return texto.isBlank() ? null : LocalTime.parse(texto);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Horário da aula inválido");
        }
    }
}
