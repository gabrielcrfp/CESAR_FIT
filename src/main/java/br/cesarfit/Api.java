package br.cesarfit;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.*;
@RestController @RequestMapping("/api") public class Api {
 final Operacoes op; final Repositorio repo; public Api(Operacoes o,Repositorio r){op=o;repo=r;}
 @GetMapping public List<Registro> listar(){return repo.findAll();}
 public record Pedido(String tipo,String nome,double valor,Long referencia,String acao,Map<String,String> campos){}
 @PostMapping public Registro salvar(@RequestBody Pedido p){return op.salvar(p.tipo(),p.nome(),p.valor(),p.referencia(),p.acao(),p.campos());}
 @PutMapping("/{id}") public Registro editar(@PathVariable Long id,@RequestBody Pedido p){return op.editar(id,p.nome(),p.valor(),p.referencia(),p.acao(),p.campos());}
 @DeleteMapping("/{id}") public void excluir(@PathVariable Long id){op.excluir(id);}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,String>> erro(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("erro",String.valueOf(e.getMessage())));}
}
