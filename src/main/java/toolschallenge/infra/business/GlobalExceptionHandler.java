package toolschallenge.infra.business;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import toolschallenge.infra.response.ErroResponse;

/**
 * Converte toda exceção em {@link ErroResponse} com o status HTTP adequado:
 * 400 dado inválido | 404 não encontrado | 409 regra de negócio/conflito | 500 erro inesperado.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErroResponse> handleBusiness(BusinessException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(new ErroResponse(e.getErrorCode(), e.getMessage(), e.getSuggestion()));
    }

    // dois estornos simultâneos do mesmo pagamento: o segundo perde pelo @Version
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErroResponse> handleConcorrencia(ObjectOptimisticLockingFailureException e) {
        return handleBusiness(new BusinessException(BusinessMessage.E131));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleGeral(Exception e) {
        log.error("Erro não mapeado", e);
        BusinessMessage erro = BusinessMessage.E500;
        return ResponseEntity.status(erro.getHttpStatus())
                .body(new ErroResponse(erro.getCode(), erro.getMessage(), erro.getSuggestion()));
    }

    // Bean Validation do corpo (@Valid): devolve todos os campos inválidos de uma vez
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        BusinessMessage erro = BusinessMessage.E400;
        ErroResponse corpo = new ErroResponse(erro.getCode(), "Requisição com campos inválidos", erro.getSuggestion());
        e.getBindingResult().getFieldErrors().forEach(f ->
                corpo.getCampos().add(new ErroResponse.Campo(f.getField(), f.getDefaultMessage())));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    // JSON malformado ou com tipo incompatível
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        BusinessMessage erro = BusinessMessage.E400;
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroResponse(erro.getCode(), "Corpo da requisição ausente ou com JSON inválido", erro.getSuggestion()));
    }
}
