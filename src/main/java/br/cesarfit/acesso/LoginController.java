package br.cesarfit.acesso;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Login e conta de acesso (primeiro acesso, pedido de "esqueci minha senha", troca de senha e redefinição pela gestão). */
@RestController
@RequestMapping("/api")
public class LoginController {
    public record Pedido(String usuario, String senha) {}
    public record PedidoPrimeiroAcesso(String usuario, String confirmacao, String senha, String repeticao) {}
    public record PedidoEsqueci(String usuario) {}
    public record PedidoTroca(Perfil perfil, Long id, String atual, String nova, String repeticao) {}

    private final EntrarNoSistema entrar;
    private final CriarPrimeiroAcesso primeiroAcesso;
    private final TrocarSenha trocarSenha;
    private final RedefinirAcesso redefinir;
    private final PedirRedefinicaoDeSenha esqueci;
    private final ResponderPedidoDeRedefinicao responder;

    public LoginController(EntrarNoSistema entrar, CriarPrimeiroAcesso primeiroAcesso, TrocarSenha trocarSenha,
            RedefinirAcesso redefinir, PedirRedefinicaoDeSenha esqueci, ResponderPedidoDeRedefinicao responder) {
        this.entrar = entrar;
        this.primeiroAcesso = primeiroAcesso;
        this.trocarSenha = trocarSenha;
        this.redefinir = redefinir;
        this.esqueci = esqueci;
        this.responder = responder;
    }

    @PostMapping("/login")
    public EntrarNoSistema.Entrada entrar(@RequestBody Pedido p) {
        return entrar.executar(p.usuario(), p.senha());
    }

    @PostMapping("/conta/primeiro-acesso")
    public Sessao primeiroAcesso(@RequestBody PedidoPrimeiroAcesso p) {
        return primeiroAcesso.executar(p.usuario(), p.confirmacao(), p.senha(), p.repeticao());
    }

    @PostMapping("/conta/esqueci")
    public PedirRedefinicaoDeSenha.Resultado esqueci(@RequestBody PedidoEsqueci p) {
        return esqueci.executar(p.usuario());
    }

    @GetMapping("/conta/pedidos-redefinicao")
    public java.util.List<ResponderPedidoDeRedefinicao.Pendente> pedidosPendentes() {
        return responder.pendentes();
    }

    @PostMapping("/conta/pedidos-redefinicao/{id}/liberacao")
    public Map<String, String> liberar(@PathVariable Long id) {
        responder.liberar(id);
        return Map.of("mensagem", "Redefinição liberada. No próximo login a pessoa cria uma nova senha.");
    }

    @PostMapping("/conta/pedidos-redefinicao/{id}/recusa")
    public Map<String, String> recusar(@PathVariable Long id) {
        responder.recusar(id);
        return Map.of("mensagem", "Pedido recusado. A senha atual continua valendo.");
    }

    @PutMapping("/conta/senha")
    public Map<String, String> trocarSenha(@RequestBody PedidoTroca p) {
        trocarSenha.executar(p.perfil(), p.id(), p.atual(), p.nova(), p.repeticao());
        return Map.of("mensagem", "Senha alterada.");
    }

    @GetMapping("/conta/{perfil}/{id}")
    public RedefinirAcesso.Situacao situacao(@PathVariable Perfil perfil, @PathVariable Long id) {
        return redefinir.situacao(perfil, id);
    }

    @DeleteMapping("/conta/{perfil}/{id}")
    public Map<String, String> redefinir(@PathVariable Perfil perfil, @PathVariable Long id) {
        redefinir.executar(perfil, id);
        return Map.of("mensagem", "Acesso redefinido. No próximo login a pessoa cria uma nova senha.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> erro(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", String.valueOf(e.getMessage())));
    }
}
