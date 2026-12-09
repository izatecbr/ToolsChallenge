package toolschallenge.app.pagamento.bean;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import toolschallenge.app.pagamento.domain.PagamentoEntity;

import java.math.BigDecimal;

/** Simulação: valor abaixo do mínimo (padrão R$ 1,00) é NEGADO; a partir dele, AUTORIZADO. */
@Component
public class AutorizadorPorValor implements Autorizador {
    private final BigDecimal valorMinimo;

    public AutorizadorPorValor(@Value("${pagamento.valor-minimo:1.00}") BigDecimal valorMinimo) {
        this.valorMinimo = valorMinimo;
    }

    @Override
    public boolean autoriza(PagamentoEntity pagamento) {
        return pagamento.getValor().compareTo(valorMinimo) >= 0;
    }
}
