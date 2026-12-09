package toolschallenge.app.pagamento;

import org.junit.jupiter.api.Test;
import toolschallenge.app.pagamento.domain.FormaPagamentoTipo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FormaPagamentoTipoTest {

    @Test
    void avistaAceitaSomenteUmaParcela() {
        assertThat(FormaPagamentoTipo.AVISTA.aceitaParcelas(1)).isTrue();
        assertThat(FormaPagamentoTipo.AVISTA.aceitaParcelas(2)).isFalse();
    }

    @Test
    void parceladoExigeDuasParcelasOuMais() {
        assertThat(FormaPagamentoTipo.PARCELADO_LOJA.aceitaParcelas(1)).isFalse();
        assertThat(FormaPagamentoTipo.PARCELADO_LOJA.aceitaParcelas(2)).isTrue();
        assertThat(FormaPagamentoTipo.PARCELADO_EMISSOR.aceitaParcelas(12)).isTrue();
    }

    @Test
    void converteADescricaoDoContrato() {
        assertThat(FormaPagamentoTipo.daDescricao("PARCELADO EMISSOR")).isEqualTo(FormaPagamentoTipo.PARCELADO_EMISSOR);
        assertThatThrownBy(() -> FormaPagamentoTipo.daDescricao("PARCELADO_EMISSOR"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
