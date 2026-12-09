package toolschallenge.app.pagamento.bean;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import toolschallenge.app.pagamento.api.PagamentoRequest;
import toolschallenge.app.pagamento.api.PagamentoResponse;
import toolschallenge.infra.response.ErroResponse;
import toolschallenge.infra.util.Exemplos;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
@Tag(name = "Pagamentos", description = "Pagamento, estorno e consulta de transações com cartão de crédito")
public class PagamentoResource {
    private final PagamentoService service;

    @PostMapping
    @Operation(summary = "Realiza um pagamento",
            description = "Grava a transação e devolve o NSU e o status. Valor abaixo de 1.00 é NEGADO (simulação do emissor); "
                    + "o pagamento negado também é gravado e pode ser consultado.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = {
                    @ExampleObject(name = "Autorizado (valor >= 1.00)", value = Exemplos.PAGAMENTO),
                    @ExampleObject(name = "Negado (valor < 1.00)", value = Exemplos.PAGAMENTO_NEGADO),
                    @ExampleObject(name = "Parcelado loja", value = Exemplos.PAGAMENTO_PARCELADO)})))
    @ApiResponse(responseCode = "201", description = "Transação registrada (AUTORIZADO ou NEGADO)",
            content = @Content(schema = @Schema(implementation = PagamentoResponse.class),
                    examples = @ExampleObject(value = Exemplos.RESPOSTA_PAGAMENTO)))
    @ApiResponse(responseCode = "400", description = "Campos inválidos ou parcelas incompatíveis com o tipo",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "409", description = "Já existe uma transação com o mesmo id",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public ResponseEntity<PagamentoResponse> pagar(@Valid @RequestBody PagamentoRequest requisicao) {
        PagamentoResponse response = service.pagar(requisicao);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.getTransacao().getId()).toUri();
        return ResponseEntity.created(local).body(response);
    }

    @PostMapping("/{id}/estorno")
    @Operation(summary = "Estorna um pagamento",
            description = "Somente pagamento AUTORIZADO pode ser estornado; o status passa a CANCELADO.")
    @ApiResponse(responseCode = "200", description = "Pagamento estornado",
            content = @Content(schema = @Schema(implementation = PagamentoResponse.class),
                    examples = @ExampleObject(value = Exemplos.RESPOSTA_ESTORNO)))
    @ApiResponse(responseCode = "404", description = "Pagamento não encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "409", description = "Pagamento NEGADO ou já CANCELADO",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public PagamentoResponse estornar(@Parameter(description = "Id da transação", example = "100023568900001")
                                      @PathVariable String id) {
        return service.estornar(id);
    }

    @GetMapping
    @Operation(summary = "Consulta todos os pagamentos", description = "Na ordem em que foram recebidos.")
    @ApiResponse(responseCode = "200", description = "Lista de pagamentos (vazia se não houver)")
    public List<PagamentoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um pagamento pelo id da transação")
    @ApiResponse(responseCode = "200", description = "Pagamento encontrado",
            content = @Content(schema = @Schema(implementation = PagamentoResponse.class)))
    @ApiResponse(responseCode = "404", description = "Pagamento não encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public PagamentoResponse consultar(@Parameter(description = "Id da transação", example = "100023568900001")
                                       @PathVariable String id) {
        return service.consultar(id);
    }
}
