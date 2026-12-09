package toolschallenge.app.pagamento.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import toolschallenge.app.pagamento.domain.PagamentoEntity;
import toolschallenge.app.pagamento.domain.PagamentoStatus;
import toolschallenge.infra.util.Formatos;

/** Resposta de pagamento, estorno e consulta: o mesmo formato do contrato, com valores em texto. */
@Getter
@Setter
@Schema(name = "PagamentoResponse", description = "Transação de pagamento")
public class PagamentoResponse {
    private TransacaoResponse transacao;

    public static PagamentoResponse of(PagamentoEntity pagamento) {
        DescricaoResponse descricao = new DescricaoResponse();
        descricao.setValor(Formatos.escreverValor(pagamento.getValor()));
        descricao.setDataHora(Formatos.escreverDataHora(pagamento.getDataHora()));
        descricao.setEstabelecimento(pagamento.getEstabelecimento());
        descricao.setNsu(pagamento.getNsu());
        descricao.setCodigoAutorizacao(pagamento.getCodigoAutorizacao());
        descricao.setStatus(pagamento.getStatus());

        FormaPagamentoResponse forma = new FormaPagamentoResponse();
        forma.setTipo(pagamento.getTipo().getDescricao());
        forma.setParcelas(String.valueOf(pagamento.getParcelas()));

        TransacaoResponse transacao = new TransacaoResponse();
        transacao.setCartao(pagamento.getCartao());
        transacao.setId(pagamento.getId());
        transacao.setDescricao(descricao);
        transacao.setFormaPagamento(forma);

        PagamentoResponse response = new PagamentoResponse();
        response.setTransacao(transacao);
        return response;
    }

    @Getter
    @Setter
    @JsonPropertyOrder({"cartao", "id", "descricao", "formaPagamento"})
    @Schema(name = "TransacaoResponse")
    public static class TransacaoResponse {
        @Schema(example = "4444********1234")
        private String cartao;
        @Schema(example = "100023568900001")
        private String id;
        private DescricaoResponse descricao;
        private FormaPagamentoResponse formaPagamento;
    }

    @Getter
    @Setter
    @JsonPropertyOrder({"valor", "dataHora", "estabelecimento", "nsu", "codigoAutorizacao", "status"})
    @Schema(name = "DescricaoResponse")
    public static class DescricaoResponse {
        @Schema(example = "500.50")
        private String valor;
        @Schema(example = "01/05/2021 18:30:00")
        private String dataHora;
        @Schema(example = "PetShop Mundo cão")
        private String estabelecimento;
        @Schema(description = "Número sequencial único da transação", example = "1234567890")
        private String nsu;
        @Schema(description = "Ausente quando o pagamento é NEGADO", example = "147258369")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private String codigoAutorizacao;
        @Schema(example = "AUTORIZADO")
        private PagamentoStatus status;
    }

    @Getter
    @Setter
    @JsonPropertyOrder({"tipo", "parcelas"})
    @Schema(name = "FormaPagamentoResponse")
    public static class FormaPagamentoResponse {
        @Schema(example = "AVISTA")
        private String tipo;
        @Schema(example = "1")
        private String parcelas;
    }
}
