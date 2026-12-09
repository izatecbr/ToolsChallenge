package toolschallenge.app.pagamento.domain;

import java.util.Arrays;

/** Tipos de forma de pagamento; a descrição é o texto do contrato JSON (com espaço). */
public enum FormaPagamentoTipo {
    AVISTA("AVISTA"),
    PARCELADO_LOJA("PARCELADO LOJA"),
    PARCELADO_EMISSOR("PARCELADO EMISSOR");

    private final String descricao;

    FormaPagamentoTipo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isParcelado() {
        return this != AVISTA;
    }

    // à vista = 1 parcela; parcelado = 2 ou mais
    public boolean aceitaParcelas(int parcelas) {
        return isParcelado() ? parcelas >= 2 : parcelas == 1;
    }

    public static FormaPagamentoTipo daDescricao(String descricao) {
        return Arrays.stream(values())
                .filter(t -> t.descricao.equals(descricao))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tipo de pagamento desconhecido: " + descricao));
    }
}
