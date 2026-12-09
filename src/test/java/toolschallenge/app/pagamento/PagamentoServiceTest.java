package toolschallenge.app.pagamento;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import toolschallenge.app.pagamento.api.PagamentoRequest;
import toolschallenge.app.pagamento.api.PagamentoResponse;
import toolschallenge.app.pagamento.bean.AutorizadorPorValor;
import toolschallenge.app.pagamento.bean.PagamentoRepository;
import toolschallenge.app.pagamento.bean.PagamentoService;
import toolschallenge.app.pagamento.domain.FormaPagamentoTipo;
import toolschallenge.app.pagamento.domain.PagamentoEntity;
import toolschallenge.app.pagamento.domain.PagamentoStatus;
import toolschallenge.infra.business.BusinessException;
import toolschallenge.infra.business.RegistroDuplicadoException;
import toolschallenge.infra.business.RegistroNaoLocalizadoException;
import toolschallenge.infra.util.GeradorCodigo;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {
    @Mock
    private PagamentoRepository repository;
    @Mock
    private GeradorCodigo gerador;

    private PagamentoService service;

    @BeforeEach
    void preparar() {
        service = new PagamentoService(repository, new AutorizadorPorValor(new BigDecimal("1.00")), gerador);
    }

    @Test
    void autorizaGerandoNsuECodigo() {
        when(gerador.nsu()).thenReturn("1234567890");
        when(gerador.codigoAutorizacao()).thenReturn("147258369");
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));

        PagamentoResponse.TransacaoResponse transacao = service.pagar(requisicao("500.5", "AVISTA", "1")).getTransacao();

        assertThat(transacao.getDescricao().getStatus()).isEqualTo(PagamentoStatus.AUTORIZADO);
        assertThat(transacao.getDescricao().getValor()).isEqualTo("500.50");
        assertThat(transacao.getDescricao().getNsu()).isEqualTo("1234567890");
        assertThat(transacao.getDescricao().getCodigoAutorizacao()).isEqualTo("147258369");
    }

    @Test
    void negaAbaixoDeUmRealSemCodigoDeAutorizacao() {
        when(gerador.nsu()).thenReturn("1234567890");
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));

        PagamentoResponse.DescricaoResponse descricao = service.pagar(requisicao("0.99", "AVISTA", "1")).getTransacao().getDescricao();

        assertThat(descricao.getStatus()).isEqualTo(PagamentoStatus.NEGADO);
        assertThat(descricao.getCodigoAutorizacao()).isNull();
        verify(gerador, never()).codigoAutorizacao();
    }

    @Test
    void recusaIdDuplicado() {
        when(repository.existsById("100023568900001")).thenReturn(true);

        assertThatThrownBy(() -> service.pagar(requisicao("500.50", "AVISTA", "1")))
                .isInstanceOf(RegistroDuplicadoException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void recusaValorZero() {
        assertThatThrownBy(() -> service.pagar(requisicao("0.00", "AVISTA", "1")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    void recusaParcelasIncompativeisComOTipo() {
        assertThatThrownBy(() -> service.pagar(requisicao("500.50", "AVISTA", "3")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("AVISTA");
        assertThatThrownBy(() -> service.pagar(requisicao("500.50", "PARCELADO LOJA", "1")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("PARCELADO LOJA");
    }

    @Test
    void recusaDataInexistente() {
        PagamentoRequest requisicao = requisicao("500.50", "AVISTA", "1");
        requisicao.getTransacao().getDescricao().setDataHora("31/02/2021 18:30:00");

        assertThatThrownBy(() -> service.pagar(requisicao))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("31/02/2021");
    }

    @Test
    void estornaPagamentoAutorizado() {
        when(repository.findById("1")).thenReturn(Optional.of(pagamento(PagamentoStatus.AUTORIZADO)));
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));

        assertThat(service.estornar("1").getTransacao().getDescricao().getStatus()).isEqualTo(PagamentoStatus.CANCELADO);
    }

    @Test
    void naoEstornaNegadoNemCancelado() {
        when(repository.findById("1")).thenReturn(Optional.of(pagamento(PagamentoStatus.NEGADO)));
        when(repository.findById("2")).thenReturn(Optional.of(pagamento(PagamentoStatus.CANCELADO)));

        assertThatThrownBy(() -> service.estornar("1")).isInstanceOf(BusinessException.class).hasMessageContaining("NEGADO");
        assertThatThrownBy(() -> service.estornar("2")).isInstanceOf(BusinessException.class).hasMessageContaining("CANCELADO");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void consultaInexistente() {
        when(repository.findById("999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultar("999")).isInstanceOf(RegistroNaoLocalizadoException.class);
    }

    static PagamentoRequest requisicao(String valor, String tipo, String parcelas) {
        PagamentoRequest.DescricaoRequest descricao = new PagamentoRequest.DescricaoRequest();
        descricao.setValor(valor);
        descricao.setDataHora("01/05/2021 18:30:00");
        descricao.setEstabelecimento("PetShop Mundo cão");

        PagamentoRequest.FormaPagamentoRequest forma = new PagamentoRequest.FormaPagamentoRequest();
        forma.setTipo(tipo);
        forma.setParcelas(parcelas);

        PagamentoRequest.TransacaoRequest transacao = new PagamentoRequest.TransacaoRequest();
        transacao.setCartao("4444********1234");
        transacao.setId("100023568900001");
        transacao.setDescricao(descricao);
        transacao.setFormaPagamento(forma);

        PagamentoRequest requisicao = new PagamentoRequest();
        requisicao.setTransacao(transacao);
        return requisicao;
    }

    private static PagamentoEntity pagamento(PagamentoStatus status) {
        PagamentoEntity pagamento = new PagamentoEntity();
        pagamento.setId("1");
        pagamento.setCartao("4444********1234");
        pagamento.setValor(new BigDecimal("500.50"));
        pagamento.setDataHora(java.time.LocalDateTime.of(2021, 5, 1, 18, 30));
        pagamento.setEstabelecimento("PetShop Mundo cão");
        pagamento.setNsu("1234567890");
        pagamento.setStatus(status);
        pagamento.setTipo(FormaPagamentoTipo.AVISTA);
        pagamento.setParcelas(1);
        return pagamento;
    }
}
