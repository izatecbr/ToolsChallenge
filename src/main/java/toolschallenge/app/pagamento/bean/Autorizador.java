package toolschallenge.app.pagamento.bean;

import toolschallenge.app.pagamento.domain.PagamentoEntity;

/**
 * Decide se o emissor autoriza o pagamento.
 * Hoje é uma simulação ({@link AutorizadorPorValor}); uma regra real (limite, antifraude, bandeira)
 * entra como outra implementação, sem tocar no {@link PagamentoService}.
 */
public interface Autorizador {
    boolean autoriza(PagamentoEntity pagamento);
}
