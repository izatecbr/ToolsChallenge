package toolschallenge.app.pagamento.domain;

public enum PagamentoStatus {
    AUTORIZADO,
    NEGADO,
    // resultado do estorno de um pagamento AUTORIZADO
    CANCELADO
}
