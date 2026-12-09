package toolschallenge.infra.business;

import org.springframework.http.HttpStatus;

/**
 * Catálogo das mensagens de negócio: código, mensagem (com parâmetros %s), sugestão e status HTTP.
 * Centralizar aqui evita textos espalhados pelo código e deixa o contrato de erro previsível para quem consome a API.
 */
public enum BusinessMessage {
    E400("400", "%s", "Revise os dados enviados", HttpStatus.BAD_REQUEST),
    E404("404", "Não existe um registro de %s com o %s: %s informado", "O registro deve existir previamente", HttpStatus.NOT_FOUND),
    E102("102", "Já existe um registro com %s igual a(o) %s", "O registro deve ser único", HttpStatus.CONFLICT),

    E120("120", "A forma de pagamento %s não permite %s parcela(s)", "AVISTA: 1 parcela | PARCELADO LOJA e PARCELADO EMISSOR: 2 parcelas ou mais", HttpStatus.BAD_REQUEST),
    E121("121", "O valor do pagamento deve ser maior que zero", "Informe um valor positivo com até 2 casas decimais", HttpStatus.BAD_REQUEST),
    E122("122", "Data e hora inválida: %s", "Use o formato dd/MM/yyyy HH:mm:ss", HttpStatus.BAD_REQUEST),

    E130("130", "O pagamento %s não pode ser estornado: status %s", "Somente pagamentos AUTORIZADO podem ser estornados", HttpStatus.CONFLICT),
    E131("131", "O registro foi alterado por outra requisição", "Consulte o registro novamente e repita a operação", HttpStatus.CONFLICT),

    E500("500", "Erro não mapeado", "Contacte o Suporte Técnico", HttpStatus.INTERNAL_SERVER_ERROR),
    ;

    private final String code;
    private final String message;
    private final String suggestion;
    private final HttpStatus httpStatus;

    BusinessMessage(String code, String message, String suggestion, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.suggestion = suggestion;
        this.httpStatus = httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
