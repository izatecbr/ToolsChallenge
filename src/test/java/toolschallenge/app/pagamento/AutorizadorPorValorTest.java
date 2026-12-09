package toolschallenge.app.pagamento;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import toolschallenge.app.pagamento.bean.AutorizadorPorValor;
import toolschallenge.app.pagamento.domain.PagamentoEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AutorizadorPorValorTest {
    private final AutorizadorPorValor autorizador = new AutorizadorPorValor(new BigDecimal("1.00"));

    @ParameterizedTest(name = "valor {0} -> autoriza {1}")
    @CsvSource({"0.01,false", "0.99,false", "1.00,true", "1,true", "1.01,true", "500.50,true"})
    void negaAbaixoDeUmReal(String valor, boolean esperado) {
        PagamentoEntity pagamento = new PagamentoEntity();
        pagamento.setValor(new BigDecimal(valor));
        assertThat(autorizador.autoriza(pagamento)).isEqualTo(esperado);
    }
}
