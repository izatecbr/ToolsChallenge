package toolschallenge.app.pagamento.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Solicitação de pagamento. Os campos chegam como texto, conforme o contrato;
 * o formato é validado aqui e a conversão (BigDecimal, LocalDateTime, enum) é feita no service.
 */
@Getter
@Setter
@Schema(name = "PagamentoRequest", description = "Solicitação de pagamento")
public class PagamentoRequest {
    @Valid
    @NotNull(message = "é obrigatório")
    private TransacaoRequest transacao;

    @Getter
    @Setter
    @Schema(name = "TransacaoRequest")
    public static class TransacaoRequest {
        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = "^\\d{4,6}\\*{4,9}\\d{4}$", message = "deve vir mascarado, ex.: 4444********1234")
        @Schema(description = "Cartão mascarado", example = "4444********1234")
        private String cartao;

        @NotBlank(message = "é obrigatório")
        @Size(max = 36, message = "deve ter no máximo 36 caracteres")
        @Schema(description = "Identificador único da transação", example = "100023568900001")
        private String id;

        @Valid
        @NotNull(message = "é obrigatório")
        private DescricaoRequest descricao;

        @Valid
        @NotNull(message = "é obrigatório")
        private FormaPagamentoRequest formaPagamento;
    }

    @Getter
    @Setter
    @Schema(name = "DescricaoRequest")
    public static class DescricaoRequest {
        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = "^\\d{1,13}(\\.\\d{1,2})?$", message = "deve ser um número com até 2 casas decimais, ex.: 500.50")
        @Schema(description = "Valor com ponto decimal. Abaixo de 1.00 a transação é NEGADA (simulação)", example = "500.50")
        private String valor;

        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = "^\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}$", message = "deve estar no formato dd/MM/yyyy HH:mm:ss")
        @Schema(description = "Data e hora da transação (dd/MM/yyyy HH:mm:ss)", example = "01/05/2021 18:30:00")
        private String dataHora;

        @NotBlank(message = "é obrigatório")
        @Size(max = 100, message = "deve ter no máximo 100 caracteres")
        @Schema(example = "PetShop Mundo cão")
        private String estabelecimento;
    }

    @Getter
    @Setter
    @Schema(name = "FormaPagamentoRequest")
    public static class FormaPagamentoRequest {
        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = "^(AVISTA|PARCELADO LOJA|PARCELADO EMISSOR)$", message = "deve ser AVISTA, PARCELADO LOJA ou PARCELADO EMISSOR")
        @Schema(allowableValues = {"AVISTA", "PARCELADO LOJA", "PARCELADO EMISSOR"}, example = "AVISTA")
        private String tipo;

        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = "^[1-9]\\d?$", message = "deve ser um número inteiro de 1 a 99")
        @Schema(description = "AVISTA: 1 | PARCELADO: 2 ou mais", example = "1")
        private String parcelas;
    }
}
