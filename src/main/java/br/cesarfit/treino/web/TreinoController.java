package br.cesarfit.treino.web;

import br.cesarfit.treino.application.*;
import br.cesarfit.treino.domain.SolicitacaoDeFichaRepository;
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
    private final RegistrarTreino registrarTreino;
    private final DesfazerRegistroDeTreino desfazerRegistro;
    private final ConsultarTreinosDoAluno treinosDoAluno;
    private final SolicitarFicha solicitarFicha;
    private final ResponderSolicitacao responderSolicitacao;
    private final SolicitacaoDeFichaRepository solicitacoes;

    public TreinoController(SalvarExercicio salvarExercicio, ExcluirExercicio excluirExercicio,
            SalvarInstrutor salvarInstrutor, ExcluirInstrutor excluirInstrutor, CriarFicha criarFicha,
            AlterarFicha alterarFicha, ExcluirFicha excluirFicha, ConsultarTreino consultar,
            EnviarDemonstracao enviarDemonstracao, RegistrarTreino registrarTreino,
            DesfazerRegistroDeTreino desfazerRegistro, ConsultarTreinosDoAluno treinosDoAluno,
            SolicitarFicha solicitarFicha, ResponderSolicitacao responderSolicitacao,
            SolicitacaoDeFichaRepository solicitacoes) {
        this.salvarExercicio = salvarExercicio;
        this.excluirExercicio = excluirExercicio;
        this.salvarInstrutor = salvarInstrutor;
        this.excluirInstrutor = excluirInstrutor;
        this.criarFicha = criarFicha;
        this.alterarFicha = alterarFicha;
        this.excluirFicha = excluirFicha;
        this.consultar = consultar;
        this.enviarDemonstracao = enviarDemonstracao;
        this.registrarTreino = registrarTreino;
        this.desfazerRegistro = desfazerRegistro;
        this.treinosDoAluno = treinosDoAluno;
        this.solicitarFicha = solicitarFicha;
        this.responderSolicitacao = responderSolicitacao;
        this.solicitacoes = solicitacoes;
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
        Long solicitacaoId = id(p.campo("solicitacaoId"));
        var ficha = solicitacaoId == null ? criarFicha.executar(ficha(p)) : responderSolicitacao.aprovar(solicitacaoId, ficha(p));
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

    /** Treinos registrados pelo aluno, com o resumo (semana, último treino e próximo treino sugerido). */
    @GetMapping("/alunos/{alunoId}/treinos")
    public TreinoApresentacao.TreinosDoAluno treinosDoAluno(@PathVariable Long alunoId) {
        return TreinoApresentacao.treinosDoAluno(treinosDoAluno.executar(alunoId));
    }

    @PostMapping("/alunos/{alunoId}/treinos")
    public TreinoApresentacao.Registro registrarTreino(@PathVariable Long alunoId, @RequestBody RegistroDeTreinoComando c) {
        return TreinoApresentacao.registro(registrarTreino.executar(alunoId, c));
    }

    @DeleteMapping("/alunos/{alunoId}/treinos/{registroId}")
    public void desfazerTreino(@PathVariable Long alunoId, @PathVariable Long registroId) {
        desfazerRegistro.executar(alunoId, registroId);
    }

    /** Pedidos de ficha dos alunos (o professor filtra os seus na tela). */
    @GetMapping("/solicitacoes")
    public List<TreinoApresentacao.Item> listarSolicitacoes() {
        return solicitacoes.todas().stream().map(TreinoApresentacao::solicitacao).toList();
    }

    @GetMapping("/alunos/{alunoId}/solicitacoes")
    public List<TreinoApresentacao.Item> solicitacoesDoAluno(@PathVariable Long alunoId) {
        return solicitacoes.doAluno(alunoId).stream().map(TreinoApresentacao::solicitacao).toList();
    }

    @PostMapping("/alunos/{alunoId}/solicitacoes")
    public TreinoApresentacao.Item solicitarFicha(@PathVariable Long alunoId, @RequestBody SolicitacaoComando c) {
        return TreinoApresentacao.solicitacao(solicitarFicha.executar(alunoId, c));
    }

    @DeleteMapping("/alunos/{alunoId}/solicitacoes/{id}")
    public TreinoApresentacao.Item cancelarSolicitacao(@PathVariable Long alunoId, @PathVariable Long id) {
        return TreinoApresentacao.solicitacao(responderSolicitacao.cancelar(alunoId, id));
    }

    /** Recusa: o professor explica o motivo. A aprovação é a criação da ficha com campos.solicitacaoId. */
    public record Recusa(Long instrutorId, String motivo) {}

    @PostMapping("/solicitacoes/{id}/recusa")
    public TreinoApresentacao.Item recusarSolicitacao(@PathVariable Long id, @RequestBody Recusa r) {
        return TreinoApresentacao.solicitacao(responderSolicitacao.recusar(id, r.instrutorId(), r.motivo()));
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
                    p.campo("obs_" + id), p.campo("duracaoMinutos_" + id)));
        }
        return new FichaComando(p.referencia(), p.nome(), id(p.campo("instrutorId")), p.campo("objetivo"),
                p.campo("observacoes"), data(p.campo("inicio")), p.campo("duracao"), data(p.campo("validade")), itens,
                "true".equals(p.campo("substituir")));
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
