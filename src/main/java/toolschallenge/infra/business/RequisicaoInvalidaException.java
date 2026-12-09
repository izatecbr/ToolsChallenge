package toolschallenge.infra.business;

public class RequisicaoInvalidaException extends BusinessException {
    public RequisicaoInvalidaException(String mensagem) {
        super(BusinessMessage.E400, mensagem);
    }
}
