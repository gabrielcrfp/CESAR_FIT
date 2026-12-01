package br.cesarfit.avaliacao.web.rest;

import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converte ErroDeNegocio em 400. */
@RestControllerAdvice
public class ErroHandler {
    @ExceptionHandler(ErroDeNegocio.class)
    public ResponseEntity<Map<String, String>> tratar(ErroDeNegocio erro) {
        return ResponseEntity.badRequest().body(Map.of("erro", erro.getMessage()));
    }
}
