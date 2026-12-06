package br.cesarfit.acesso;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login")
public class LoginController {
    public record Pedido(String usuario, String senha) {}

    private final EntrarNoSistema entrar;

    public LoginController(EntrarNoSistema entrar) {
        this.entrar = entrar;
    }

    @PostMapping
    public Sessao entrar(@RequestBody Pedido p) {
        return entrar.executar(p.usuario(), p.senha());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> erro(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", String.valueOf(e.getMessage())));
    }
}
