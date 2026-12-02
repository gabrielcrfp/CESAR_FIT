package br.cesarfit.financeiro.web;

import br.cesarfit.financeiro.domain.ErroFinanceiro;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converte as regras violadas do financeiro em 400 com a mensagem para a tela. */
@RestControllerAdvice(assignableTypes = FinanceiroController.class)
public class ErroFinanceiroHandler {
    @ExceptionHandler(ErroFinanceiro.class)
    public ResponseEntity<Map<String, String>> regra(ErroFinanceiro erro) {
        return ResponseEntity.badRequest().body(Map.of("erro", erro.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> corpoInvalido(HttpMessageNotReadableException erro) {
        return ResponseEntity.badRequest().body(Map.of("erro", "Dados inválidos: confira datas, números e opções"));
    }
}
