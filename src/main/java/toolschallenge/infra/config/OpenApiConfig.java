package toolschallenge.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("ToolsChallenge - API de Pagamentos")
                .version("1.0")
                .description("""
                        Pagamento, estorno e consulta de transações com cartão de crédito.

                        **Simulação da autorização:** valor abaixo de R$ 1,00 é NEGADO; a partir de R$ 1,00 é AUTORIZADO.
                        Todo pagamento é gravado (inclusive o negado) e só o AUTORIZADO pode ser estornado (vira CANCELADO).
                        """));
    }
}
