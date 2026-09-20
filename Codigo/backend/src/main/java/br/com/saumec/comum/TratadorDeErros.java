package br.com.saumec.comum;

import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Transforma erro em resposta amigavel para o React.
 *
 * Sem este arquivo, qualquer erro viraria uma pagina enorme de erro do Java.
 * Com ele, o front recebe algo simples: { "erro": "O campo material e obrigatorio." }
 *
 * Vale para a API inteira, nao so para solicitacoes.
 */
@RestControllerAdvice
public class TratadorDeErros {

    // Quando o usuario manda um dado invalido (campo vazio, quantidade zero...).
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> dadoInvalido(IllegalArgumentException erro) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", erro.getMessage()));
    }

    // Quando procuramos algo que nao existe (uma solicitacao apagada, por exemplo).
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(NoSuchElementException erro) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", erro.getMessage()));
    }

}
