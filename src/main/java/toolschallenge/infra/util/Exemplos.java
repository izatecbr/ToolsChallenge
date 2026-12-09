package toolschallenge.infra.util;

/** Payloads de exemplo exibidos no Swagger (os mesmos do enunciado). */
public final class Exemplos {
    private Exemplos() {
    }

    public static final String PAGAMENTO = """
            {
              "transacao": {
                "cartao": "4444********1234",
                "id": "100023568900001",
                "descricao": {
                  "valor": "500.50",
                  "dataHora": "01/05/2021 18:30:00",
                  "estabelecimento": "PetShop Mundo cão"
                },
                "formaPagamento": {
                  "tipo": "AVISTA",
                  "parcelas": "1"
                }
              }
            }""";

    public static final String PAGAMENTO_NEGADO = """
            {
              "transacao": {
                "cartao": "4444********1234",
                "id": "100023568900002",
                "descricao": {
                  "valor": "0.50",
                  "dataHora": "01/05/2021 18:35:00",
                  "estabelecimento": "PetShop Mundo cão"
                },
                "formaPagamento": {
                  "tipo": "AVISTA",
                  "parcelas": "1"
                }
              }
            }""";

    public static final String PAGAMENTO_PARCELADO = """
            {
              "transacao": {
                "cartao": "5555********4321",
                "id": "100023568900003",
                "descricao": {
                  "valor": "1200.00",
                  "dataHora": "02/05/2021 10:15:00",
                  "estabelecimento": "Loja de Móveis Casa Boa"
                },
                "formaPagamento": {
                  "tipo": "PARCELADO LOJA",
                  "parcelas": "6"
                }
              }
            }""";

    public static final String RESPOSTA_PAGAMENTO = """
            {
              "transacao": {
                "cartao": "4444********1234",
                "id": "100023568900001",
                "descricao": {
                  "valor": "500.50",
                  "dataHora": "01/05/2021 18:30:00",
                  "estabelecimento": "PetShop Mundo cão",
                  "nsu": "1234567890",
                  "codigoAutorizacao": "147258369",
                  "status": "AUTORIZADO"
                },
                "formaPagamento": {
                  "tipo": "AVISTA",
                  "parcelas": "1"
                }
              }
            }""";

    public static final String RESPOSTA_ESTORNO = """
            {
              "transacao": {
                "cartao": "4444********1234",
                "id": "100023568900001",
                "descricao": {
                  "valor": "500.50",
                  "dataHora": "01/05/2021 18:30:00",
                  "estabelecimento": "PetShop Mundo cão",
                  "nsu": "1234567890",
                  "codigoAutorizacao": "147258369",
                  "status": "CANCELADO"
                },
                "formaPagamento": {
                  "tipo": "AVISTA",
                  "parcelas": "1"
                }
              }
            }""";
}
