package toolschallenge.infra.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Corpo padrão de toda resposta de erro da API. */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(name = "Erro", description = "Corpo padrão das respostas de erro")
public class ErroResponse {
    @Schema(description = "Código da mensagem de negócio", example = "102")
    private String codigo;
    @Schema(description = "O que aconteceu", example = "Já existe um registro com transacao.id igual a(o) 100023568900001")
    private String mensagem;
    @Schema(description = "Como resolver", example = "O registro deve ser único")
    private String sugestao;
    @Schema(description = "Campos inválidos (somente em erros de validação)")
    private List<Campo> campos = new ArrayList<>();

    public ErroResponse(String codigo, String mensagem, String sugestao) {
        this.codigo = codigo;
        this.mensagem = mensagem;
        this.sugestao = sugestao;
    }

    @Getter
    @Setter
    @Schema(name = "CampoInvalido")
    public static class Campo {
        @Schema(example = "transacao.descricao.valor")
        private String campo;
        @Schema(example = "deve ser um número com até 2 casas decimais, ex.: 500.50")
        private String mensagem;

        public Campo(String campo, String mensagem) {
            this.campo = campo;
            this.mensagem = mensagem;
        }
    }
}
