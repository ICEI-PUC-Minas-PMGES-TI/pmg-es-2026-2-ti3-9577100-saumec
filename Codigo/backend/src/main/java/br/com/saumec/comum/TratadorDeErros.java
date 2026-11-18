package br.com.saumec.comum;

import java.util.Map;
import java.util.NoSuchElementException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/**
 * Transforma erro em resposta amigavel para o React.
 *
 * Toda resposta de erro tem o mesmo formato: { "erro": "O campo material é obrigatório." }
 *
 * Vale para a API inteira:
 *   400 - dado invalido (IllegalArgumentException, JSON ou parametro malformado)
 *   404 - nao encontrado (NoSuchElementException)
 *   409 - a operacao conflita com o estado atual (IllegalStateException, chave estrangeira)
 *   401/403 e outros - ResponseStatusException e erros do proprio Spring
 *   500 - qualquer outro erro: o detalhe vai so para o log, nunca para a tela
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    // Quando o usuario manda um dado invalido (campo vazio, quantidade zero...).
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> dadoInvalido(IllegalArgumentException erro) {
        return resposta(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> requisicaoMalformada(Exception erro) {
        return resposta(HttpStatus.BAD_REQUEST, "Os dados enviados estão em um formato inválido.");
    }

    // Quando procuramos algo que nao existe (uma solicitacao apagada, por exemplo).
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(NoSuchElementException erro) {
        return resposta(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    // Quando a acao nao combina com a situacao atual (ex.: cotar item ja comprado).
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflito(IllegalStateException erro) {
        return resposta(HttpStatus.CONFLICT, erro.getMessage());
    }

    // Duas pessoas alteraram o mesmo registro ao mesmo tempo (ex.: devolução da mesma sobra).
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, String>> concorrencia(OptimisticLockingFailureException erro) {
        return resposta(HttpStatus.CONFLICT,
                "Este registro acabou de ser alterado por outra pessoa. Atualize a tela e tente de novo.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integridade(DataIntegrityViolationException erro) {
        log.warn("Operação recusada pelo banco: {}", erro.getMostSpecificCause().getMessage());
        return resposta(HttpStatus.CONFLICT,
                "Não foi possível concluir: o registro está ligado a outros dados do sistema.");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> comStatus(ResponseStatusException erro) {
        return resposta(erro.getStatusCode(), erro.getReason());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> inesperado(Exception erro) {
        // Erros do proprio Spring (rota inexistente, metodo nao permitido...) ja sabem o status.
        if (erro instanceof ErrorResponse respostaDoSpring) {
            HttpStatusCode status = respostaDoSpring.getStatusCode();
            return resposta(status, status.value() == 404
                    ? "Endereço não encontrado."
                    : "Não foi possível atender a requisição.");
        }

        log.error("Erro inesperado na API", erro);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro inesperado. Tente novamente ou avise o administrador.");
    }

    private ResponseEntity<Map<String, String>> resposta(HttpStatusCode status, String mensagem) {
        return ResponseEntity.status(status)
                .body(Map.of("erro", mensagem == null ? "Erro ao processar a requisição." : mensagem));
    }

}
