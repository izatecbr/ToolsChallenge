package toolschallenge.infra.business;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Exceção de regra de negócio: carrega código, sugestão e status HTTP vindos do {@link BusinessMessage}. */
@Getter
public class BusinessException extends RuntimeException {
    private final String errorCode;
    private final String suggestion;
    private final HttpStatus httpStatus;

    public BusinessException(BusinessMessage error, Object... params) {
        super(String.format(error.getMessage(), params));
        this.errorCode = error.getCode();
        this.suggestion = error.getSuggestion();
        this.httpStatus = error.getHttpStatus();
    }
}
