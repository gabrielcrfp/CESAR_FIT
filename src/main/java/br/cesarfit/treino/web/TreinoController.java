package br.cesarfit.treino.web;

import br.cesarfit.treino.application.*;
import java.time.LocalDate;
import java.util.*;
import java.io.IOException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

/** Endpoints do Treino. Recebe o formulário da tela e o traduz em comandos dos casos de uso. */
@RestController
@RequestMapping("/api/treino")
public class TreinoController {
    /** Formato enviado pela tela: campos extras ficam em um mapa chave-valor. */
    public record Pedido(String nome, Long referencia, String detalhes, Map<String, String> campos) {
        String campo(String chave) {
            return campos == null ? "" : Objects.toString(campos.get(chave), "").trim();
        }
    }

    public record Resposta(Long id, String estado) {}

    private final SalvarExercicio salvarExercicio;
    private final ExcluirExercicio excluirExercicio;
    private final SalvarInstrutor salvarInstrutor;
    private final ExcluirInstrutor excluirInstrutor;
    private final CriarFicha criarFicha;
    private final AlterarFicha alterarFicha;
    private final ExcluirFicha excluirFicha;
    private final ConsultarTreino consultar;
    private final EnviarDemonstracao enviarDemonstracao;

    public TreinoController(SalvarExercicio salvarExercicio, ExcluirExercicio excluirExercicio,
            SalvarInstrutor salvarInstrutor, ExcluirInstrutor excluirInstrutor, CriarFicha criarFicha,
            AlterarFicha alterarFicha, ExcluirFicha excluirFicha, ConsultarTreino consultar,
            EnviarDemonstracao enviarDemonstracao) {
        this.salvarExercicio = salvarExercicio;
        this.excluirExercicio = excluirExercicio;
        this.salvarInstrutor = salvarInstrutor;
        this.excluirInstrutor = excluirInstrutor;
        this.criarFicha = criarFicha;
        this.alterarFicha = alterarFicha;
        this.excluirFicha = excluirFicha;
        this.consultar = consultar;
        this.enviarDemonstracao = enviarDemonstracao;
    }

    @GetMapping("/exercicios")
    public List<TreinoApresentacao.Item> listarExercicios() {
        return consultar.exercicios().stream().map(TreinoApresentacao::exercicio).toList();
    }

    @GetMapping("/instrutores")
    public List<TreinoApresentacao.Item> listarInstrutores() {
        return consultar.instrutores().stream().map(TreinoApresentacao::instrutor).toList();
    }

    @GetMapping("/fichas")
    public List<TreinoApresentacao.Item> listarFichas() {
        return consultar.fichas().stream().map(TreinoApresentacao::ficha).toList();
    }

    @PostMapping("/exercicios")
    public Resposta cadastrarExercicio(@RequestBody Pedido p) {
        return new Resposta(salvarExercicio.executar(null, exercicio(p)).id(), "REGISTRADO");
    }

    @PutMapping("/exercicios/{id}")
    public Resposta alterarExercicio(@PathVariable Long id, @RequestBody Pedido p) {
        return new Resposta(salvarExercicio.executar(id, exercicio(p)).id(), "REGISTRADO");
    }

    @DeleteMapping("/exercicios/{id}")
    public void excluirExercicio(@PathVariable Long id) {
        excluirExercicio.executar(id);
    }

    @PostMapping("/instrutores")
    public Resposta cadastrarInstrutor(@RequestBody Pedido p) {
        var instrutor = salvarInstrutor.executar(null, instrutor(p));
        return new Resposta(instrutor.id(), instrutor.ativo() ? "ATIVO" : "INATIVO");
    }

    @PutMapping("/instrutores/{id}")
    public Resposta alterarInstrutor(@PathVariable Long id, @RequestBody Pedido p) {
        var instrutor = salvarInstrutor.executar(id, instrutor(p));
        return new Resposta(instrutor.id(), instrutor.ativo() ? "ATIVO" : "INATIVO");
    }

    @DeleteMapping("/instrutores/{id}")
    public void excluirInstrutor(@PathVariable Long id) {
        excluirInstrutor.executar(id);
    }

    /** Cria uma ficha nova (também usado para renovar a partir de outra). */
    @PostMapping("/fichas")
    public Resposta criarFicha(@RequestBody Pedido p) {
        var ficha = criarFicha.executar(ficha(p));
        return new Resposta(ficha.id(), ficha.estado().name());
    }

    @PutMapping("/fichas/{id}")
    public Resposta alterarFicha(@PathVariable Long id, @RequestBody Pedido p) {
        var ficha = alterarFicha.executar(id, ficha(p));
        return new Resposta(ficha.id(), ficha.estado().name());
    }

    @DeleteMapping("/fichas/{id}")
    public void excluirFicha(@PathVariable Long id) {
        excluirFicha.executar(id);
    }

    /** Upload da imagem de execução; devolve o caminho a ser gravado no exercício. */
    @PostMapping("/exercicios/demonstracao")
    public Map<String, String> enviarDemonstracao(@RequestParam("arquivo") MultipartFile arquivo) throws IOException {
        return Map.of("caminho", enviarDemonstracao.executar(arquivo.getBytes()).caminho());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> arquivoGrande() {
        return ResponseEntity.badRequest().body(Map.of("erro", "A imagem pode ter no máximo 5 MB"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> erro(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", String.valueOf(e.getMessage())));
    }

    private static ExercicioComando exercicio(Pedido p) {
        return new ExercicioComando(p.nome(), p.campo("musculo"), id(p.campo("equipamentoId")),
                p.detalhes(), p.campo("demonstracao"));
    }

    private static InstrutorComando instrutor(Pedido p) {
        return new InstrutorComando(p.nome(), p.campo("cref"), p.campo("especialidade"), p.campo("telefone"),
                p.campo("situacao"));
    }

    private static FichaComando ficha(Pedido p) {
        List<FichaComando.Item> itens = new ArrayList<>();
        for (String texto : p.campo("exercicioIds").split(",")) {
            if (texto.isBlank()) continue;
            Long id = id(texto.trim());
            if (id == null) throw new IllegalArgumentException("A seleção de exercícios da ficha é inválida");
            itens.add(new FichaComando.Item(id, p.campo("divisao_" + id), p.campo("series_" + id),
                    p.campo("repeticoes_" + id), p.campo("descansoSegundos_" + id), p.campo("carga_" + id),
                    p.campo("obs_" + id)));
        }
        return new FichaComando(p.referencia(), p.nome(), id(p.campo("instrutorId")), p.campo("objetivo"),
                p.campo("observacoes"), data(p.campo("inicio")), p.campo("duracao"), data(p.campo("validade")), itens);
    }

    private static Long id(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : Long.valueOf(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static LocalDate data(String texto) {
        try {
            return texto.isBlank() ? null : LocalDate.parse(texto);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
