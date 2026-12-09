package toolschallenge.infra.business;

public class RegistroNaoLocalizadoException extends BusinessException {
    public RegistroNaoLocalizadoException(String entidade, String campo, Object valor) {
        super(BusinessMessage.E404, entidade, campo, valor);
    }

    public RegistroNaoLocalizadoException(String entidade, Object valor) {
        this(entidade, "ID", valor);
    }
}
