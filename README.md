# ToolsChallenge — API de Pagamentos

API REST de pagamentos com cartão de crédito: **pagamento**, **estorno** e **consulta**, no contrato JSON do desafio.

## Como executar

Requisitos: **Java 21** e **Maven 3.9+**. Não é preciso instalar banco: por padrão a API usa H2 em memória.

```bash
mvn spring-boot:run
```

| Recurso | Endereço |
|---|---|
| Swagger (documentação e testes) | http://localhost:8080/swagger-ui.html |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Console do H2 | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:pagamentos`, usuário `sa`, sem senha) |

Testes:

```bash
mvn test
```

## Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| `POST` | `/pagamentos` | Realiza o pagamento | `201` + header `Location` |
| `POST` | `/pagamentos/{id}/estorno` | Estorna o pagamento | `200` |
| `GET` | `/pagamentos` | Consulta todos (ordem de recebimento) | `200` (lista vazia se não houver) |
| `GET` | `/pagamentos/{id}` | Consulta pelo id da transação | `200` |

### Pagamento

```json
{
  "transacao": {
    "cartao": "4444********1234",
    "id": "100023568900001",
    "descricao": {
      "valor": "500.50",
      "dataHora": "01/05/2021 18:30:00",
      "estabelecimento": "PetShop Mundo cão"
    },
    "formaPagamento": {
      "tipo": "AVISTA",
      "parcelas": "1"
    }
  }
}
```

A resposta devolve a mesma transação acrescida de `nsu`, `codigoAutorizacao` e `status` em `descricao`. O estorno e as consultas respondem no mesmo formato.

## Regras de negócio

| Regra | Resultado |
|---|---|
| `id` da transação já existente | `409` — código `102` |
| Valor `<= 0`, mais de 2 casas decimais ou não numérico | `400` — não grava |
| Data inexistente ou fora do formato `dd/MM/yyyy HH:mm:ss` | `400` — não grava |
| Cartão sem máscara (ex.: `4444555566661234`) | `400` — o número completo nunca é aceito nem gravado |
| `AVISTA` com parcelas ≠ 1 / `PARCELADO LOJA` ou `PARCELADO EMISSOR` com menos de 2 | `400` — código `120` |
| **Valor de `0.01` a `0.99`** | gravado com status **`NEGADO`**, sem `codigoAutorizacao` |
| **Valor a partir de `1.00`** | gravado com status **`AUTORIZADO`** |
| Estorno de pagamento `AUTORIZADO` | status passa a **`CANCELADO`** |
| Estorno de pagamento `NEGADO` ou já `CANCELADO` | `409` — código `130` |
| Consulta ou estorno de id inexistente | `404` |

### Simulação da autorização

Não há emissor real, então a decisão é simulada de forma **determinística** para que qualquer cenário possa ser reproduzido: **abaixo de R$ 1,00 a transação é negada**. O limite fica em `pagamento.valor-minimo` (`application.properties`).

A decisão está isolada na interface `Autorizador` (implementação `AutorizadorPorValor`). Uma regra real (limite do cartão, antifraude, integração com a bandeira) entra como outra implementação, sem alterar o `PagamentoService`.

### Erros

Todo erro segue o mesmo corpo:

```json
{
  "codigo": "400",
  "mensagem": "Requisição com campos inválidos",
  "sugestao": "Revise os dados enviados",
  "campos": [
    { "campo": "transacao.descricao.valor", "mensagem": "deve ser um número com até 2 casas decimais, ex.: 500.50" }
  ]
}
```

As mensagens ficam centralizadas no enum `BusinessMessage` (código, texto, sugestão e status HTTP).

## Decisões técnicas

- **Valores em `BigDecimal`**, convertidos direto do texto (nunca via `double`), com escala 2 e coluna `NUMERIC(15,2)`. Na saída, `toPlainString()` garante `"500.50"` (nunca `5E+2`).
- **Contrato em texto**: o JSON do desafio traz números e datas como string. O formato é validado no request (Bean Validation) e a conversão para `BigDecimal`, `LocalDateTime` e enum acontece no service. As datas usam `ResolverStyle.STRICT`, então `31/02/2021` é recusada em vez de virar `03/03/2021`.
- **Id único**: o `id` da transação é a chave primária. Além da checagem prévia, o `saveAndFlush` converte a violação de chave de duas requisições simultâneas em `409`.
- **Concorrência no estorno**: `@Version` (trava otimista) impede que dois estornos simultâneos do mesmo pagamento passem juntos; o segundo recebe `409`.
- **Pagamento negado também é gravado**, como num autorizador real, e aparece nas consultas.
- **Banco versionado com Flyway** (`db/migration`): o mesmo script roda no H2 e no PostgreSQL; o Hibernate apenas valida (`ddl-auto=validate`).

## Banco de dados

O banco é escolhido por **perfil do Spring**, sem alterar código.

### H2 em memória (padrão)

Nenhuma configuração. Os dados somem ao parar a aplicação.

### H2 em arquivo

Os dados ficam em `./data/pagamentos.mv.db` e sobrevivem a reinícios:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=arquivo
```

Configuração em `application-arquivo.properties`:

```properties
spring.datasource.url=jdbc:h2:file:./data/pagamentos;AUTO_SERVER=TRUE
```

### PostgreSQL

1. Crie o banco:
   ```sql
   CREATE DATABASE pagamentos;
   ```
2. Informe a conexão por variáveis de ambiente (os valores abaixo são os padrões):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/pagamentos
   export DB_USER=postgres
   export DB_PASSWORD=sua_senha
   ```
3. Suba com o perfil `postgres`:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=postgres
   ```

O Flyway cria a tabela na primeira subida. Configuração em `application-postgres.properties`. A senha vem sempre do ambiente, nunca do repositório.

Para usar outro banco (MySQL, Oracle…), basta incluir o driver no `pom.xml` e criar um `application-<perfil>.properties` com a URL.

## Estrutura

Organizada por domínio (`app`) e infraestrutura reaproveitável (`infra`), em camadas MVC:

```
src/main/java/toolschallenge
├── app/pagamento
│   ├── api
│   │   ├── PagamentoRequest        # contrato de entrada + Bean Validation
│   │   └── PagamentoResponse       # contrato de saída
│   ├── bean
│   │   ├── PagamentoResource       # controller REST + documentação OpenAPI
│   │   ├── PagamentoService        # regras de negócio e transação
│   │   ├── PagamentoRepository     # Spring Data JPA
│   │   ├── Autorizador             # decisão do emissor (interface)
│   │   └── AutorizadorPorValor     # simulação: < 1.00 = NEGADO
│   └── domain
│       ├── PagamentoEntity         # tabela tab_pagamento
│       ├── PagamentoStatus         # AUTORIZADO | NEGADO | CANCELADO
│       └── FormaPagamentoTipo      # AVISTA | PARCELADO LOJA | PARCELADO EMISSOR
└── infra
    ├── business                    # BusinessMessage, exceções e GlobalExceptionHandler
    ├── response                    # ErroResponse
    ├── config                      # OpenAPI
    └── util                        # formatos, exemplos do Swagger, gerador de NSU/código
```

## Collection do Postman

[`postman/ToolsChallenge.postman_collection.json`](postman/ToolsChallenge.postman_collection.json): importe no Postman e rode pelo **Runner** (ou request a request). A variável `baseUrl` aponta para `http://localhost:8080`.

| Pasta | Cenários |
|---|---|
| 1. Pagamento | autorizado (`500.50`), **negado (`0.50`)**, limite (`1.00` autorizado), parcelado loja, parcelado emissor |
| 2. Validações | id duplicado (409), campos inválidos (400 com a lista), parcelas incompatíveis, valor zero, data inexistente, JSON malformado |
| 3. Consulta | todos, por id (autorizado e negado), inexistente (404) |
| 4. Estorno | estorno do autorizado, estorno repetido (409), estorno do negado (409), inexistente (404), consulta após o estorno |

Cada request tem asserções (status HTTP, status da transação, códigos de erro). Os ids são gerados a cada execução, então a collection pode rodar várias vezes sem reiniciar a API.

![Collection no Postman: pagamento autorizado com as 6 asserções aprovadas](postman/print.png)

## Testes

| Classe | Tipo | Cobre |
|---|---|---|
| `AutorizadorPorValorTest` | unitário | limites `0.99` / `1.00` |
| `FormaPagamentoTipoTest` | unitário | parcelas por tipo |
| `PagamentoServiceTest` | unitário (Mockito) | autorização, negação, duplicidade, validações e estorno |
| `PagamentoResourceTest` | integração (MockMvc + H2) | fluxo HTTP completo com os payloads do desafio |

## Tecnologias

Java 21 · Spring Boot 4.1 · Spring Data JPA · Bean Validation · Flyway · H2 · PostgreSQL · springdoc-openapi · Lombok · JUnit 5 · Mockito
