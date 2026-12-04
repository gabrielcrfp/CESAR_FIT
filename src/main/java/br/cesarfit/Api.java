package br.cesarfit;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.*;
@RestController @RequestMapping("/api") public class Api {
 final Operacoes op; final Repositorio repo; public Api(Operacoes o,Repositorio r){op=o;repo=r;}
 @GetMapping public List<Registro> listar(){return repo.findByTipoNotIn(List.of("convidado", "visitaConvidado", "avaliacao", "feedback", "meta", "progresso", "ficha", "exercicio", "instrutor", "execucao",
   "modalidade", "sala", "aula", "reserva"));}
 public record Pedido(String tipo,String nome,double valor,Long referencia,String acao,Map<String,String> campos){}
 @PostMapping public Registro salvar(@RequestBody Pedido p){return op.salvar(p.tipo(),p.nome(),p.valor(),p.referencia(),p.acao(),p.campos());}
 @PutMapping("/{id}") public Registro editar(@PathVariable Long id,@RequestBody Pedido p){return op.editar(id,p.nome(),p.valor(),p.referencia(),p.acao(),p.campos());}
 public record PedidoAluno(String nome, Map<String,String> campos, Long planoId) {}
 @PostMapping("/alunos") public Operacoes.CadastroAluno cadastrarAluno(@RequestBody PedidoAluno p) {
  return op.cadastrarAluno(null, p.nome(), p.campos(), p.planoId());
 }

 @PutMapping("/alunos/{id}") public Operacoes.CadastroAluno atualizarAluno(@PathVariable Long id, @RequestBody PedidoAluno p) {
  return op.cadastrarAluno(id, p.nome(), p.campos(), p.planoId());
 }

 public record PedidoConvidado(String nome) {}

 @GetMapping("/alunos/{alunoId}/convidados")
 public Operacoes.ConvidadosAluno consultarConvidados(@PathVariable Long alunoId) {
  return op.consultarConvidados(alunoId);
 }

 @PostMapping("/alunos/{alunoId}/convidados")
 public Operacoes.ConvidadosAluno incluirConvidado(@PathVariable Long alunoId, @RequestBody PedidoConvidado p) {
  return op.salvarConvidado(alunoId, null, p.nome());
 }

 @PutMapping("/alunos/{alunoId}/convidados/{convidadoId}")
 public Operacoes.ConvidadosAluno editarConvidado(
     @PathVariable Long alunoId, @PathVariable Long convidadoId, @RequestBody PedidoConvidado p) {
  return op.salvarConvidado(alunoId, convidadoId, p.nome());
 }

 @DeleteMapping("/alunos/{alunoId}/convidados/{convidadoId}")
 public Operacoes.ConvidadosAluno excluirConvidado(@PathVariable Long alunoId, @PathVariable Long convidadoId) {
  return op.excluirConvidado(alunoId, convidadoId);
 }

 @PostMapping("/alunos/{alunoId}/convidados/{convidadoId}/visitas")
 public Operacoes.ConvidadosAluno registrarVisitaConvidado(
     @PathVariable Long alunoId, @PathVariable Long convidadoId) {
  return op.registrarVisitaConvidado(alunoId, convidadoId);
 }

 @DeleteMapping("/{id}") public void excluir(@PathVariable Long id){op.excluir(id);}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,String>> erro(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("erro",String.valueOf(e.getMessage())));}
}
