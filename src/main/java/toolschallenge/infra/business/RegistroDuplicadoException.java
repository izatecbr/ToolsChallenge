package toolschallenge.infra.business;

public class RegistroDuplicadoException extends BusinessException {
    public RegistroDuplicadoException(String campo, Object valor) {
        super(BusinessMessage.E102, campo, valor);
    }
}
