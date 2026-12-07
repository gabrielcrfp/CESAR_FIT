package br.cesarfit.acesso;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Login e conta de acesso (primeiro acesso, esqueci a senha, troca de senha e redefinição pela gestão). */
@RestController
@RequestMapping("/api")
public class LoginController {
    public record Pedido(String usuario, String senha) {}
    public record PedidoPrimeiroAcesso(String usuario, String confirmacao, String senha, String repeticao) {}
    public record PedidoTroca(Perfil perfil, Long id, String atual, String nova, String repeticao) {}

    private final EntrarNoSistema entrar;
    private final CriarPrimeiroAcesso primeiroAcesso;
    private final TrocarSenha trocarSenha;
    private final RedefinirAcesso redefinir;
    private final RecuperarSenha recuperar;

    public LoginController(EntrarNoSistema entrar, CriarPrimeiroAcesso primeiroAcesso, TrocarSenha trocarSenha,
            RedefinirAcesso redefinir, RecuperarSenha recuperar) {
        this.entrar = entrar;
        this.primeiroAcesso = primeiroAcesso;
        this.trocarSenha = trocarSenha;
        this.redefinir = redefinir;
        this.recuperar = recuperar;
    }

    @PostMapping("/login")
    public EntrarNoSistema.Entrada entrar(@RequestBody Pedido p) {
        return entrar.executar(p.usuario(), p.senha());
    }

    @PostMapping("/conta/primeiro-acesso")
    public Sessao primeiroAcesso(@RequestBody PedidoPrimeiroAcesso p) {
        return primeiroAcesso.executar(p.usuario(), p.confirmacao(), p.senha(), p.repeticao());
    }

    @PostMapping("/conta/recuperar")
    public Sessao recuperar(@RequestBody PedidoPrimeiroAcesso p) {
        return recuperar.executar(p.usuario(), p.confirmacao(), p.senha(), p.repeticao());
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
