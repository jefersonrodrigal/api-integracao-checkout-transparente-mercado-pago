# Mercado Pago API

API REST em Spring Boot que faz a integração com o [Mercado Pago](https://www.mercadopago.com.br/developers/pt/docs).
Hoje ela expõe a criação e a renovação de **Access Tokens OAuth** e o ciclo completo de **orders de pagamento** (cartão, Pix e boleto): criação, consulta, busca, transações, processamento, captura, cancelamento e reembolso. Também lista os **meios de pagamento** e os **tipos de documento** disponíveis. O projeto segue a **Clean Architecture**,
para que novos recursos (pagamentos, preferências, webhooks) entrem sem misturar regra de negócio com detalhes de HTTP ou do Mercado Pago.

## Sumário

- [Tecnologias](#tecnologias)
- [Requisitos](#requisitos)
- [Configuração](#configuração)
- [Como executar](#como-executar)
- [Documentação da API (Swagger)](#documentação-da-api-swagger)
- [Endpoints](#endpoints)
  - [Fluxo das orders](#fluxo-das-orders)
- [Erros](#erros)
- [Credenciais do Mercado Pago](#credenciais-do-mercado-pago)
- [Arquitetura](#arquitetura)
- [Testes](#testes)
- [Como adicionar um novo recurso](#como-adicionar-um-novo-recurso)
- [Referências](#referências)
- [Licença](#licença)

## Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 21 | Linguagem |
| Spring Boot | 4.2.0 | Web MVC, RestClient, configuração |
| springdoc-openapi | 3.2.1 | Documentação OpenAPI e Swagger UI |
| Jackson | 3.x | JSON |
| JUnit 5 | — | Testes |
| Maven Wrapper | — | Build (`mvnw` / `mvnw.cmd`) |

## Requisitos

- JDK 21
- Acesso à internet para `https://api.mercadopago.com`. O Maven Wrapper baixa o Maven sozinho.

## Configuração

As configurações ficam em [`src/main/resources/application.yaml`](src/main/resources/application.yaml), com o prefixo `mercadopago`:

| Propriedade | Variável de ambiente | Padrão | Descrição |
|---|---|---|---|
| `mercadopago.base-url` | — | `https://api.mercadopago.com` | URL base da API do Mercado Pago |
| `mercadopago.access-token` | `MP_ACCESS_TOKEN` | *(vazio)* | Access Token (teste ou produção) enviado como `Bearer` nas chamadas autenticadas, como `/v1/orders` |
| `mercadopago.connect-timeout` | — | `10s` | Tempo máximo para abrir a conexão |
| `mercadopago.read-timeout` | — | `30s` | Tempo máximo para esperar a resposta |

> ⚠️ **Nunca coloque credenciais no `application.yaml` nem as envie ao repositório.** Use o `.env` ou variáveis de ambiente.
> O Client Secret e o Access Token são chaves privadas.

### Arquivo `.env` (recomendado para desenvolvimento)

O `application.yaml` importa o arquivo `.env` da pasta de execução, se ele existir
(`spring.config.import: optional:file:.env[.properties]`).

1. Use o [`.env.exemplo`](.env.exemplo) como modelo. Ele explica cada campo e não contém valores reais.
2. Preencha o `.env` na raiz do projeto, no formato `CHAVE=valor`, **sem aspas**:

   ```properties
   MP_ACCESS_TOKEN=APP_USR-...
   ```

3. Rode a aplicação a partir da raiz do projeto. O caminho do `.env` é relativo à pasta de execução; na IDE,
   confira se o *working directory* é a raiz.

O `.env` e qualquer `.env.*` estão no `.gitignore`, exceto o `.env.exemplo`. Certificados e chaves (`*.pem`, `*.key`, `*.p12`,
`*.pfx`, `*.jks`) também ficam fora do repositório.
Variáveis de ambiente do sistema têm prioridade sobre o `.env`.

### Variáveis de ambiente

Exemplo no PowerShell:

```powershell
$env:MP_ACCESS_TOKEN = "<access-token>"
```

## Como executar

```powershell
.\mvnw.cmd spring-boot:run
```

Por padrão a aplicação sobe em `http://localhost:8080`. Para usar outra porta:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8089"
```

Para gerar o JAR:

```powershell
.\mvnw.cmd clean package
```

```powershell
java -jar target/checkouttransparente-0.0.1-SNAPSHOT.jar
```

## Documentação da API (Swagger)

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/api/v1/docs` |
| Especificação OpenAPI (JSON) | `http://localhost:8080/api/v1/doc-json` |

**Personalização da interface**

| O que | Onde |
|---|---|
| Título, versão, descrição (como usar, idempotência, formato de erro) e link para a referência do Mercado Pago | `presentation/docs/OpenApiConfig` |
| Grupos na ordem do fluxo: Autenticação, Orders, Meios de pagamento, Tipos de documento | `OpenApiConfig` (lista de tags) e `@Tag(name = ApiTags...)` em cada controller |
| Rotas na ordem de uso (criar → buscar → consultar → transações → processar → capturar → cancelar → reembolsar) | `OpenApiConfig.PATH_ORDER` |
| Resumo e descrição em português em cada rota | `@Operation` nos controllers |
| Respostas de erro em todas as rotas, no formato `ErrorResponseDTO` e com exemplo: `400`, `503`; `404` nas rotas com `{id}`; `409` nas rotas com `X-Idempotency-Key`; `500` e `502` nas rotas que usam o `MP_ACCESS_TOKEN` (não em `/auth`) | `OpenApiConfig.standardErrorResponses` |
| Título da aba, idioma `pt-BR` e folha de estilo do tema | `presentation/docs/SwaggerThemeTransformer` |
| Tema visual (barra superior com o nome da API, cabeçalho em cartão, botões), compatível com o modo claro e escuro do Swagger UI | `src/main/resources/static/swagger-theme.css` |
| Grupos fechados ao abrir, campo de filtro, **Try it out** já ativo, schemas recolhidos, destaque de sintaxe `monokai` e duração da requisição | `springdoc.swagger-ui` no `application.yaml` |

O `OpenApiSchemaTest` confere a personalização: metadados, ordem dos grupos e das rotas, resumo e erros em toda
operação, título e tema na página e a configuração repassada ao `swagger-initializer.js`.

**Exemplos prontos para `POST /api/v1/orders/create`.** Em **Try it out**, escolha um corpo na lista **Examples**.
Todos passam nas validações desta API, e o `OpenApiSchemaTest` confere isso.

| Exemplo | O que mostra | Observação |
|---|---|---|
| `pix` | Pix com `payer.email`, `external_reference` e itens | Pronto para enviar |
| `cartao` | Cartão de crédito com todos os blocos (pagador, endereço, itens, `config`) | Troque `token` pelo token gerado no frontend pelo CardForm/SDK JS com a Public Key. O valor do exemplo só passa na validação local e o Mercado Pago o recusa |
| `boleto` | Boleto com nome, CPF e endereço do pagador | Pronto para enviar |
| `manual` | `processing_mode = manual`, sem `transactions` e com `expiration_time` da order | Os pagamentos são adicionados depois |

Os textos dos exemplos ficam em
[`OrderExamples.java`](src/main/java/io/github/jefersonrodrigal/checkouttransparente/presentation/controllers/orders/OrderExamples.java).

## Endpoints

### `POST /api/v1/auth`: criar ou renovar Access Token

Repassa o pedido para o [`POST /oauth/token`](https://www.mercadopago.com.br/developers/pt/reference/authentication/oauth/_oauth_token/post)
do Mercado Pago, depois de validar as regras do fluxo escolhido.

**Corpo da requisição**

| Campo | Tipo | Obrigatório | Descrição |
|---|---|---|---|
| `grant_type` | string | Sim | `authorization_code`, `refresh_token` ou `client_credentials` |
| `client_id` | string | Sim | Client ID (número da aplicação) |
| `client_secret` | string | Sim | Client Secret da aplicação |
| `code` | string | Em `authorization_code` | Código recebido na Redirect URL (vale 10 minutos) |
| `redirect_uri` | string | Em `authorization_code` | Deve ser **igual** à Redirect URL configurada na aplicação |
| `code_verifier` | string | Se o PKCE estiver ativo | Verificador PKCE (43 a 128 caracteres) |
| `refresh_token` | string | Em `refresh_token` | Refresh token obtido no fluxo `authorization_code` |
| `test_token` | boolean | Não | `true` gera credenciais de sandbox |

`client_id`, `client_secret` e `grant_type` são **sempre obrigatórios no corpo**, como no `POST /oauth/token`
da documentação oficial. O servidor não guarda nem completa credenciais OAuth: sem eles, a API responde
`400 invalid_request` sem chamar o Mercado Pago.

**Fluxos**

| `grant_type` | Quando usar | Validade do token |
|---|---|---|
| `client_credentials` | A aplicação acessa os próprios recursos, sem interação do usuário | 6 horas |
| `authorization_code` | O vendedor autoriza a aplicação a agir em nome dele | 180 dias |
| `refresh_token` | Renovar um token do `authorization_code` sem nova autorização | — |

**Exemplo: `client_credentials`**

```bash
curl -X POST http://localhost:8080/api/v1/auth \
  -H "Content-Type: application/json" \
  -d '{
    "grant_type": "client_credentials",
    "client_id": "<numero-da-aplicacao>",
    "client_secret": "<client-secret>"
  }'
```

**Exemplo: `authorization_code`**

```bash
curl -X POST http://localhost:8080/api/v1/auth \
  -H "Content-Type: application/json" \
  -d '{
    "grant_type": "authorization_code",
    "code": "TG-XXXXXXXX-241983636",
    "redirect_uri": "https://seu-dominio.com/redirect",
    "code_verifier": "<opcional, se usar PKCE>"
  }'
```

**Resposta `200 OK`**

```json
{
  "access_token": "APP_USR-4934588586838432-XXXXXXXX-241983636",
  "token_type": "bearer",
  "expires_in": 15552000,
  "scope": "read write offline_access",
  "user_id": 241983636,
  "refresh_token": "TG-XXXXXXXX-241983636",
  "public_key": "APP_USR-d0a26210-XXXXXXXX-479f0400869e",
  "live_mode": true
}
```

### Fluxo das orders

Os diagramas abaixo mostram em que ordem chamar as rotas de orders e como o `status` da order muda.
As rotas estão abreviadas: `/orders/{id}/process` é `POST /api/v1/orders/{id}/process`, e assim por diante.

**Qual rota chamar em cada etapa**

```mermaid
flowchart TD
    create["POST /orders/create"] --> mode{"processing_mode"}

    mode -->|automatic| result
    mode -->|manual| created["Order criada sem pagamento processado<br/>status: created"]

    created --> add["POST /orders/{id}/transactions<br/>adiciona o pagamento (no máximo 1)"]
    add --> adjust{"Ajustar o pagamento?"}
    adjust -->|"trocar dados do meio de pagamento"| update["PUT /orders/{id}/transactions/{transactionId}"]
    adjust -->|"trocar o pagamento"| remove["DELETE /orders/{id}/transactions/{transactionId}"]
    remove --> add
    update --> process
    adjust -->|não| process["POST /orders/{id}/process"]
    process --> result{"Resultado"}

    result -->|processed| paid["Pago"]
    result -->|"action_required<br/>waiting_capture"| capture["POST /orders/{id}/capture"]
    result -->|"action_required<br/>waiting_payment / waiting_transfer"| buyer["Aguardando o comprador<br/>(Pix ou boleto)"]
    result -->|"processing"| async["Processamento assíncrono<br/>(automatic_async)"]
    result -->|"failed (402)"| failed["Falhou"]

    capture --> paid
    buyer -->|"comprador paga"| paid
    async --> paid
    paid --> refund["POST /orders/{id}/refund<br/>total (sem corpo) ou parcial"]

    created -.-> cancel["POST /orders/{id}/cancel"]
    capture -.-> cancel
    buyer -.-> cancel

    query["GET /orders/{id}<br/>GET /orders/search"] -.->|"consultam a order em qualquer etapa"| result
```

**Como o `status` da order muda**

```mermaid
flowchart LR
    start((" ")) -->|"create (manual)"| created([created])
    start -->|"create (automatic)"| action_required([action_required])
    start -->|"create (automatic)"| processed([processed])
    start -->|"create (automatic_async)"| processing([processing])
    start -->|"create (recusado)"| failed([failed])

    created -->|transactions| created
    created -->|process| action_required
    created -->|process| processed
    created -->|process| failed

    action_required -->|"capture ou pagamento"| processed
    processing -->|"assíncrono"| processed

    created -->|cancel| canceled([canceled])
    action_required -->|cancel| canceled

    processed -->|"refund total"| refunded([refunded])
```


Legenda: `transactions` são as rotas `POST`, `PUT` e `DELETE` de transações; `capture ou pagamento` é a captura
(`waiting_capture`) ou o comprador pagando o Pix ou boleto (`waiting_payment` / `waiting_transfer`); o reembolso
parcial mantém `processed` com `status_detail = partially_refunded`.

Resumo das regras de cada transição:

| Rota | A order precisa estar em | Depois |
|---|---|---|
| `POST /orders/{id}/transactions`, `PUT` e `DELETE /orders/{id}/transactions/{transactionId}` | `processing_mode = manual`, ainda não processada | Continua `created` |
| `POST /orders/{id}/process` | `processing_mode = manual`, com uma transação | `processed`, `action_required` ou `failed` |
| `POST /orders/{id}/capture` | `action_required` com `status_detail = waiting_capture` (`capture_mode = manual`) | `processed` ou `processing` |
| `POST /orders/{id}/cancel` | `created` ou `action_required` | `canceled` |
| `POST /orders/{id}/refund` | Paga (`processed`) | `refunded` (total) ou `partially_refunded` (parcial) |

Quem confere essas regras é o Mercado Pago. Se a order não está no status certo, ele responde com erro, como
`409 cannot_capture_order`, `409 cannot_cancel_order` ou `400 invalid_order_mode_for_operation`. Esta API repassa o erro.

### `POST /api/v1/orders/create`: criar order de pagamento

Cria uma order com pagamento online (cartão de crédito, cartão de débito, Pix ou boleto) pelo
[`POST /v1/orders`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/create-order/post)
do Mercado Pago. A chamada usa o Access Token configurado em `MP_ACCESS_TOKEN`.

**Headers**

| Header | Obrigatório | Descrição |
|---|---|---|
| `X-Idempotency-Key` | Não | De 1 a 128 caracteres (UUID v4 recomendado). Reenvie a **mesma** chave para repetir uma tentativa sem criar outra cobrança. Se omitido, a API gera um UUID e o devolve no mesmo header da resposta. |

**Corpo da requisição.** Usa o mesmo formato do Mercado Pago (snake_case). Valores monetários vão como texto, com 2 casas decimais ou nenhuma (`"24.50"`).

| Campo | Tipo | Obrigatório | Descrição |
|---|---|---|---|
| `type` | string | Não | Só `online` (padrão) |
| `processing_mode` | string | Não | `automatic` (padrão) ou `manual` |
| `capture_mode` | string | Não | `automatic`, `automatic_async` ou `manual` |
| `total_amount` | string | Sim\* | Deve ser **igual à soma** de `transactions.payments[].amount` |
| `external_reference` | string | Em Pix | Até 64 caracteres: letras, números, `-` e `_` |
| `transactions.payments[]` | array | Em `automatic` | Proibido em `manual` |
| `payments[].amount` | string | Sim | Valor do pagamento |
| `payments[].payment_method.id` | string | Sim | `visa`, `master`, `debelo`, `boleto`, `pix`... |
| `payments[].payment_method.type` | string | Sim | `credit_card`, `debit_card`, `ticket` ou `bank_transfer` |
| `payments[].payment_method.token` | string | Em cartões | Token do cartão (32 a 33 caracteres), gerado no frontend |
| `payments[].payment_method.installments` | integer | Não | Parcelas, de 1 a 36 |
| `payments[].payment_method.statement_descriptor` | string | Não | Texto na fatura, até 50 caracteres |
| `payments[].expiration_time` | string | Não | Validade do Pix ou do boleto em ISO 8601 (ex.: `P3D`) |
| `payer.email` | string | Em Pix e boleto | E-mail do pagador |
| `payer.first_name`, `last_name`, `entity_type`, `identification`, `phone`, `address` | — | Não\*\* | Dados do pagador (`entity_type`: `individual` ou `association`; `address.state` com 2 letras) |
| `shipment.address` | object | Não\*\* | Endereço de entrega |
| `items[]` | array | Não | Itens (`title` até 150 caracteres, `description` até 100, `unit_price` como texto) |
| `expiration_time` | string | Não | Validade da order (ISO 8601). **Só em `manual`** |
| `description` | string | Não | Descrição da compra |
| `integration_data` | object | Não | `integrator_id`, `platform_id`, `sponsor.id` |
| `config.location.state_id` | string | Não | Região do pagador (ex.: `BR-SP`) |
| `config.online.transaction_security` | object | Não | 3DS: `validation` (`on_fraud_risk` ou `never`) e `liability_shift` (só `required`; não pode ser usado com `never`) |

\* Obrigatório sempre que houver pagamentos.
\*\* A documentação indica `payer.identification`, `payer.address` e `shipment` para boleto, e `shipment` para Pix.
Enviar os dados do pagador e dos itens ajuda na aprovação.

**Exemplo: Pix**

```bash
curl -X POST http://localhost:8080/api/v1/orders/create \
  -H "Content-Type: application/json" \
  -H "X-Idempotency-Key: 0d5020ed-1af6-469c-ae06-c3bec19954bb" \
  -d '{
    "external_reference": "pedido_1234",
    "total_amount": "100.00",
    "payer": { "email": "comprador@example.com" },
    "transactions": {
      "payments": [
        { "amount": "100.00", "payment_method": { "id": "pix", "type": "bank_transfer" }, "expiration_time": "P1D" }
      ]
    }
  }'
```

**Exemplo: cartão de crédito**

```bash
curl -X POST http://localhost:8080/api/v1/orders/create \
  -H "Content-Type: application/json" \
  -d '{
    "external_reference": "pedido_1235",
    "total_amount": "50.00",
    "payer": { "email": "comprador@example.com" },
    "transactions": {
      "payments": [
        {
          "amount": "50.00",
          "payment_method": { "id": "master", "type": "credit_card", "token": "<token-do-cartao>", "installments": 1 }
        }
      ]
    },
    "config": { "online": { "transaction_security": { "validation": "on_fraud_risk", "liability_shift": "required" } } }
  }'
```

**Resposta `201 Created`** (Pix). Campos vazios são omitidos, e a chave usada volta no header `X-Idempotency-Key`.

```json
{
  "id": "ORDTST01KB00C5QRFKWERZQW5D6THPYQ",
  "type": "online",
  "status": "action_required",
  "status_detail": "waiting_transfer",
  "processing_mode": "automatic",
  "capture_mode": "automatic_async",
  "external_reference": "pedido_1234",
  "total_amount": "100.00",
  "country_code": "BR",
  "created_date": "2025-11-26T11:56:55.928Z",
  "transactions": {
    "payments": [
      {
        "id": "PAY01KB00C5QRFKWERZQW5DX6XMMJ",
        "status": "action_required",
        "status_detail": "waiting_transfer",
        "amount": "100.00",
        "expiration_time": "P1D",
        "payment_method": {
          "id": "pix",
          "type": "bank_transfer",
          "ticket_url": "https://...",
          "qr_code": "00020126...",
          "qr_code_base64": "iVBORw0KGgo..."
        }
      }
    ]
  }
}
```

O que cada meio de pagamento devolve:

| Meio | Campos úteis em `payment_method` | Situação típica |
|---|---|---|
| Pix | `qr_code` (copia e cola), `qr_code_base64` (imagem), `ticket_url`, `e2e_id` | `action_required` / `waiting_transfer` |
| Boleto | `digitable_line`, `barcode_content`, `ticket_url`, `reference`, `verification_code` | `action_required` / `waiting_payment` |
| Cartão | `installments`, `installment_amount`, `transaction_security` (3DS) | `processed` / `accredited`. Com 3DS: `action_required` / `pending_challenge`, exibir `transaction_security.url` num iframe (40 min) |

### `GET /api/v1/orders/{id}`: consultar uma order

Devolve todos os dados de uma order pelo `id` recebido na criação, chamando o
[`GET /v1/orders/{id}`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/get-order/get)
do Mercado Pago com o Access Token configurado em `MP_ACCESS_TOKEN`.

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Obrigatório. Id devolvido na criação (ex.: `ORD01J49MMW3SSBK5PSV3DFR32959`). Esta API aceita só letras, números, `-` e `_` (até 64), para que o id não altere a URL chamada |

```powershell
curl http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959
```

**Resposta (`200`)**

Traz os campos da resposta da criação e mais estes:

| Campo | Conteúdo |
|---|---|
| `user_id` | Usuário dono da aplicação que criou a order, ou seja, quem recebe o pagamento |
| `integration_data` | `application_id`, `integrator_id`, `platform_id` e `sponsor.id` |
| `items` | Itens da order (`title`, `unit_price`, `quantity`, `warranty`...) |
| `transactions.chargebacks` | Contestações dos pagamentos (`id`, `transaction_id`, `case_id`, `status`, `references`) |
| `config.payment_method` | `default_type`, `installments_cost` e regras de parcelamento (`installments.interest_free`, `installments.available`) |

Campos vazios são omitidos. O exemplo da documentação traz `"warranty": "true"` (texto); esta API devolve `true` (booleano).

**Erros específicos:** id inválido gera `400 invalid_request` localmente; `404 order_not_found` quando a order não
existe; `400 invalid_path_param` quando o Mercado Pago recusa o id.

### `POST /api/v1/orders/{id}/transactions`: adicionar pagamento a uma order manual

Adiciona um pagamento a uma order criada com `processing_mode = manual`, chamando o
[`POST /v1/orders/{order_id}/transactions`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/add-transaction-order/post)
do Mercado Pago. Depois, processe a order em `POST /api/v1/orders/{id}/process`.

**Fluxo manual completo:** criar (`/orders/create` com `processing_mode = manual`, sem `transactions`) →
adicionar o pagamento (esta rota) → processar (`/orders/{id}/process`).

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Id da order em modo manual (mesma validação da consulta) |
| `X-Idempotency-Key` | header | Opcional aqui; se omitido, um UUID é gerado e devolvido no header da resposta. 1 a 128 caracteres |
| `payments` | corpo | Obrigatório, com **exatamente um** pagamento: a documentação diz que a order aceita no máximo uma transação |
| `payments[].amount` | corpo | Maior que zero, com 0 ou 2 casas decimais. Deve bater com o `total_amount` da order (conferido pelo Mercado Pago) |
| `payments[].payment_method` | corpo | `id`, `type`, `token`, `installments`, `statement_descriptor`, com as mesmas regras da criação (token de cartão com 32 a 33 caracteres, parcelas de 1 a 36, descrição até 50) |

Pix exige `payer.email` e `external_reference` na order; boleto exige `payer.email`. Como esses dados ficam na order,
quem confere é o Mercado Pago.

No Swagger há exemplos `pix`, `cartao` e `boleto` com valor `80.00`, que combinam com o exemplo `manual` da criação.

```powershell
curl -X POST http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/transactions -H "Content-Type: application/json" -d '{\"payments\":[{\"amount\":\"80.00\",\"payment_method\":{\"id\":\"pix\",\"type\":\"bank_transfer\"}}]}'
```

**Resposta (`201`):** os pagamentos criados, no formato de `transactions.payments` da criação:

```json
{
  "payments": [
    {
      "id": "PAY01J49MMW3SSBK5PSV3DFR32959",
      "status": "created",
      "status_detail": "created",
      "amount": "24.50",
      "date_of_expiration": "2027-12-31T10:00:00.000-04:00",
      "payment_method": { "id": "visa", "type": "credit_card", "installments": 1, "installment_amount": "8.30", "statement_descriptor": "My Store" }
    }
  ]
}
```

**Erros específicos:** `400 exceeded_number_of_transactions` (a order já tem transação), `400 invalid_order_mode_for_operation`
(a order não está em modo `manual`), `404 order_not_found` e `409 idempotency_key_already_used`.

### `PUT /api/v1/orders/{id}/transactions/{transactionId}`: atualizar o meio de pagamento de uma transação

Atualiza os dados do meio de pagamento de uma transação da order, chamando o
[`PUT /v1/orders/{order_id}/transactions/{transaction_id}`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/update-transaction-order/put)
do Mercado Pago. Envie só os campos que mudam: os campos vazios não vão para o Mercado Pago.

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Id da order (mesma validação da consulta) |
| `transactionId` | caminho | Id do pagamento (ex.: `PAY01J67CQQH5904WDBVZEM4JMEP3`), devolvido na criação ou ao adicionar a transação. Letras, números, `-` e `_`, até 64 |
| `X-Idempotency-Key` | header | Opcional aqui; se omitido, um UUID é gerado e devolvido no header da resposta. 1 a 128 caracteres |
| `payment_method` | corpo | `id`, `type`, `token`, `installments`, `statement_descriptor`. Todos opcionais, mas **ao menos um** é obrigatório. Mesmas regras de formato da criação: token com 32 a 33 caracteres, parcelas de 1 a 36 e descrição até 50 |

No Swagger há os exemplos `cartao` (trocar cartão e parcelas; troque o token) e `parcelas` (só `installments`).

```powershell
curl -X PUT http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/transactions/PAY01J67CQQH5904WDBVZEM4JMEP3 -H "Content-Type: application/json" -d '{\"payment_method\":{\"installments\":6}}'
```

**Resposta (`200`):** o meio de pagamento atualizado.

```json
{
  "payment_method": { "id": "visa", "type": "credit_card", "installments": 6, "installment_amount": "8.30", "statement_descriptor": "My Store" }
}
```

O `token` que o Mercado Pago devolve não é repassado na resposta desta API.

**Erros específicos:** `400 invalid_transaction_id` (id da transação recusado pelo Mercado Pago), `400 invalid_path_param`,
`404 order_not_found` e `409 idempotency_key_already_used`.

### `DELETE /api/v1/orders/{id}/transactions/{transactionId}`: remover uma transação

Remove uma transação (pagamento) da order, chamando o
[`DELETE /v1/orders/{order_id}/transactions/{transaction_id}`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/delete-transaction-order/delete)
do Mercado Pago. Sem corpo e sem `X-Idempotency-Key`, que a documentação não pede nesta operação.

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Id da order (mesma validação da consulta) |
| `transactionId` | caminho | Id do pagamento a remover (mesma validação da atualização de transação) |

```powershell
curl -X DELETE http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/transactions/PAY01J67CQQH5904WDBVZEM4JMEP3
```

**Resposta (`204`):** sem corpo.

**Erros específicos:** id inválido gera `400 invalid_request` localmente; `400 invalid_path_param` e
`400 invalid_transaction_id` quando o Mercado Pago recusa os ids; `404 order_not_found`.

Uso típico no fluxo manual: remover o pagamento adicionado e adicionar outro com `POST /api/v1/orders/{id}/transactions`
antes de processar. A order aceita no máximo uma transação.

### `POST /api/v1/orders/{id}/process`: processar uma order manual

Processa uma order criada com `processing_mode = manual` e as transações dela, chamando o
[`POST /v1/orders/{order_id}/process`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/process-order/post)
do Mercado Pago com o Access Token configurado em `MP_ACCESS_TOKEN`. A requisição **não tem corpo**.

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Obrigatório. Id devolvido na criação; mesma validação da consulta (letras, números, `-` e `_`, até 64) |
| `X-Idempotency-Key` | header | Obrigatório no Mercado Pago, opcional aqui: se omitido, esta API gera um UUID v4. Entre 1 e 128 caracteres. A chave usada volta no mesmo header da resposta |

```powershell
curl -X POST http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/process -H "X-Idempotency-Key: 8f1c2a9e-0b7d-4e5a-9c3f-1a2b3c4d5e6f"
```

**Resposta (`200`):** a order atualizada, no mesmo formato da consulta (`GET /api/v1/orders/{id}`).

Para repetir uma tentativa com segurança, reenvie a mesma `X-Idempotency-Key`. Uma chave nova gera um novo processamento.

**Erros específicos:**

| `error` | Status | Significado |
|---|---|---|
| `invalid_order_mode_for_operation` | 400 | A order não está em modo `manual` |
| — | 402 | A order foi processada, mas alguma transação falhou. Veja `cause` |
| `order_not_found` | 404 | Order não encontrada |
| `idempotency_key_already_used` | 409 | A chave já foi usada em outra operação |

### `POST /api/v1/orders/{id}/capture`: capturar uma order autorizada

Captura totalmente uma order autorizada (todos os pagamentos dela), chamando o
[`POST /v1/orders/{order_id}/capture`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/capture-order/post)
do Mercado Pago. Serve para orders criadas com `capture_mode = manual`, que ficam com `status = action_required` e
`status_detail = waiting_capture` até a captura. A requisição **não tem corpo**.

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Obrigatório. Id devolvido na criação; mesma validação da consulta |
| `X-Idempotency-Key` | header | Obrigatório no Mercado Pago, opcional aqui: se omitido, esta API gera um UUID v4. Entre 1 e 128 caracteres. A chave usada volta no mesmo header da resposta |

```powershell
curl -X POST http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/capture -H "X-Idempotency-Key: 5d2a7c1e-9f3b-4e6a-8b0c-2e4f6a8b0c1d"
```

**Resposta (`200`):** no formato da consulta (`GET /api/v1/orders/{id}`), mas o Mercado Pago só preenche `id`, `status`,
`status_detail` e os pagamentos (`id`, `amount`, `status`, `status_detail`, `reference_id`). Os outros campos vêm nulos.
Após a captura, `status` fica `processed` (`accredited`) ou `processing` (`in_process`).

**Erros específicos:**

| `error` | Status | Significado |
|---|---|---|
| `invalid_path_param` | 400 | O Mercado Pago recusou o id da order |
| — | 402 | Alguma transação falhou. Veja `cause` |
| `order_not_found` | 404 | Order não encontrada |
| `cannot_capture_order` | 409 | O status da order não permite captura (só `action_required` com `waiting_capture`) |
| `operation_not_supported` | 409 | Operação não suportada para o status atual da order |
| `idempotency_key_already_used` | 409 | A chave já foi usada em outra operação |

### `POST /api/v1/orders/{id}/cancel`: cancelar uma order

Cancela uma order e as transações dela, chamando o
[`POST /v1/orders/{order_id}/cancel`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/cancel-order/post)
do Mercado Pago. Só orders com `status` `created` ou `action_required` podem ser canceladas. A requisição **não tem corpo**.

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Obrigatório. Id devolvido na criação; mesma validação da consulta |
| `X-Idempotency-Key` | header | Obrigatório no Mercado Pago, opcional aqui: se omitido, esta API gera um UUID v4. Entre 1 e 128 caracteres. A chave usada volta no mesmo header da resposta |

```powershell
curl -X POST http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/cancel -H "X-Idempotency-Key: 3b6e1f0a-7c2d-4a9b-8e5f-0d1c2b3a4f5e"
```

**Resposta (`200`):** a order cancelada, no mesmo formato da consulta (`GET /api/v1/orders/{id}`), com
`status = canceled`, `status_detail = canceled_transaction` e os pagamentos também em `canceled`.

**Erros específicos:**

| `error` | Status | Significado |
|---|---|---|
| `invalid_path_param` | 400 | O Mercado Pago recusou o id da order |
| `order_not_found` | 404 | Order não encontrada |
| `cannot_cancel_order` | 409 | O status da order não permite cancelamento (só `created` ou `action_required`) |
| `order_already_canceled` | 409 | A order já foi cancelada |
| `idempotency_key_already_used` | 409 | A chave já foi usada em outra operação |

### `POST /api/v1/orders/{id}/refund`: reembolsar uma order

Reembolsa uma order, total ou parcialmente, chamando o
[`POST /v1/orders/{order_id}/refund`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/refund-order/post)
do Mercado Pago.

- **Reembolso total:** envie a requisição **sem corpo** (ou sem `transactions`). Esta API também chama o Mercado Pago sem corpo.
- **Reembolso parcial:** envie a transação e o valor a devolver.

| Parâmetro | Onde | Regra |
|---|---|---|
| `id` | caminho | Obrigatório. Id devolvido na criação; mesma validação da consulta |
| `X-Idempotency-Key` | header | Obrigatório no Mercado Pago, opcional aqui: se omitido, esta API gera um UUID v4. Entre 1 e 128 caracteres. A chave usada volta no mesmo header da resposta. Reenvie a mesma chave para não reembolsar duas vezes |
| `transactions` | corpo | Opcional. No máximo **um** item |
| `transactions[].id` | corpo | Obrigatório no item: id do pagamento (mesma validação do id de transação) |
| `transactions[].amount` | corpo | Obrigatório no item: texto maior que zero, com 2 casas decimais ou nenhuma |

```powershell
# reembolso total
curl -X POST http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/refund -H "X-Idempotency-Key: 7a1b2c3d-4e5f-4a6b-9c8d-0e1f2a3b4c5d"
```

```powershell
# reembolso parcial
curl -X POST http://localhost:8080/api/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/refund -H "Content-Type: application/json" -H "X-Idempotency-Key: 9e8d7c6b-5a4f-4e3d-8c2b-1a0f9e8d7c6b" -d '{\"transactions\":[{\"id\":\"PAY01J67CQQH5904WDBVZEM4JMEP3\",\"amount\":\"10.00\"}]}'
```

**Resposta (`201`):**

```json
{
  "id": "ORD01J49MMW3SSBK5PSV3DFR32959",
  "status": "processed",
  "status_detail": "refunded",
  "transactions": {
    "refunds": [
      {
        "id": "REF01J49MMW3SSBK5PSV3DFR32959",
        "transaction_id": "PAY01JEVQM06WDW16MAQ8B5SC0MSC",
        "reference_id": "01JEVQM899NWSQC4FYWWW7KTF9",
        "amount": "24.50",
        "status": "processed",
        "e2e_id": "PIXE18236120202509281610s04cf5a1234"
      }
    ]
  }
}
```

`status_detail` vem como `refunded` (total) ou `partially_refunded` (parcial). `e2e_id` só vem em Pix.

**Erros específicos:**

| `error` | Status | Significado |
|---|---|---|
| `invalid_request` | 400 | Validação local: mais de uma transação, item sem `id` ou `amount`, valor inválido ou id inválido |
| `invalid_path_param` | 400 | O Mercado Pago recusou o id da order |
| `refund_amount_exceeds` | 400 | O valor pedido é maior que o disponível para reembolso |
| `order_not_found` | 404 | Order não encontrada |
| `transaction_not_found` | 404 | Transação não encontrada |
| `order_already_refunded`, `cannot_refund_order` | 409 | A order já foi reembolsada ou não pode ser reembolsada |
| `order_refund_already_in_process` | 409 | Já existe um reembolso total em andamento |
| `idempotency_key_already_used` | 409 | A chave já foi usada em outra operação |

### `GET /api/v1/orders/search`: buscar orders

Busca orders por período de criação e filtros, chamando o
[`GET /v1/orders`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/search-order/get)
do Mercado Pago com o Access Token configurado em `MP_ACCESS_TOKEN`.

**Parâmetros (query string)**

| Parâmetro | Obrigatório | Regra validada por esta API |
|---|---|---|
| `begin_date` | Sim | RFC 3339 (ex.: `2026-11-20T00:00:00Z` ou `2026-11-20T00:00:00-03:00`). Não pode estar no futuro nem ser posterior a `end_date` |
| `end_date` | Sim | RFC 3339. No máximo **720 horas** (30 dias fixos, não mês de calendário) depois de `begin_date` e até 5 anos atrás |
| `external_reference` | Não | Até 64 caracteres: letras, números, `-` e `_` |
| `type` | Não | Só `online` |
| `status` | Não | Repassado ao Mercado Pago. Ex.: `created`, `processed`, `action_required`, `failed`, `processing`, `refunded`, `canceled` |
| `status_detail` | Não | Repassado. Ex.: `accredited`, `waiting_capture`, `waiting_transfer`, `expired` |
| `payment_method_id` | Não | Repassado. Ex.: `pix`, `boleto`, `visa` |
| `payment_method_type` | Não | Repassado. Ex.: `bank_transfer`, `ticket`, `credit_card` |
| `page` | Não | Mínimo 1 |
| `page_size` | Não | 1 a 100 (padrão do Mercado Pago: 20) |
| `sort_by` | Não | `created_date` (padrão) ou `last_updated_date` |
| `sort_order` | Não | `asc` ou `desc` (padrão) |

Os filtros de `status`, `status_detail` e meio de pagamento não são validados aqui: o Mercado Pago valida e pode
aceitar valores novos. As datas são enviadas ao Mercado Pago convertidas para UTC
(`2026-11-20T00:00:00-03:00` vira `2026-11-20T03:00:00Z`).

**Exemplo**

```powershell
curl "http://localhost:8080/api/v1/orders/search?begin_date=2026-11-20T00:00:00Z&end_date=2026-12-04T23:59:59Z&status=processed&page_size=20"
```

**Resposta (`200`)**

Os campos são os do Mercado Pago. A diferença é que os números de `paging` vêm como número, não como texto:

```json
{
  "data": [
    {
      "id": "ORD01K9SN1Q5959CGN8QGW00EH7V5",
      "type": "online",
      "processing_mode": "automatic",
      "external_reference": "ext_ref_1234",
      "total_amount": "50.00",
      "total_paid_amount": "50.00",
      "user_id": "12345",
      "status": "processed",
      "status_detail": "accredited",
      "capture_mode": "automatic",
      "currency": "BRL",
      "created_date": "2024-08-26T13:06:51.045317772Z",
      "last_updated_date": "2024-08-26T13:06:51.045317772Z",
      "integration_data": { "application_id": "1234", "integrator_id": "dev_123", "platform_id": "1234567890" },
      "transactions": { "payments": [ { "id": "PAY01...", "status": "processed", "amount": "50.00",
        "payment_method": { "id": "pix", "type": "bank_transfer" } } ] }
    }
  ],
  "paging": { "total": 54, "total_pages": 3, "offset": 0, "limit": 20 }
}
```

### `GET /api/v1/payment-methods`: listar os meios de pagamento

Lista os meios de pagamento disponíveis para a conta do `MP_ACCESS_TOKEN`, chamando o
[`GET /v1/payment_methods`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/payment-methods/get)
do Mercado Pago. Serve para montar o checkout: quais bandeiras, Pix ou boleto aceitar, os limites de valor e as
regras do cartão. Não tem parâmetros nem corpo.

```powershell
curl http://localhost:8080/api/v1/payment-methods
```

**Resposta (`200`):** uma lista, no formato do Mercado Pago.

```json
[
  {
    "id": "master",
    "name": "Mastercard",
    "payment_type_id": "credit_card",
    "status": "active",
    "secure_thumbnail": "https://www.mercadopago.com/org-img/MP3/API/logos/master.gif",
    "thumbnail": "http://img.mlstatic.com/org-img/MP3/API/logos/master.gif",
    "deferred_capture": "supported",
    "settings": [
      {
        "card_number": { "length": 16, "validation": "standard" },
        "security_code": { "mode": "mandatory", "length": 3, "card_location": "back" },
        "bin": { "pattern": "^(5[1-5])", "exclusion_pattern": null, "installments_pattern": "^(5[1-5])" }
      }
    ],
    "additional_info_needed": ["cardholder_name", "cardholder_identification_number"],
    "min_allowed_amount": 0.5,
    "max_allowed_amount": 60000,
    "accreditation_time": 2880,
    "financial_institutions": [],
    "processing_modes": ["aggregator"]
  }
]
```

| Campo | Significado |
|---|---|
| `payment_type_id` | Tipo: `credit_card`, `debit_card`, `ticket` (boleto), `bank_transfer` (Pix)... Use com o `id` em `payment_method` ao criar a order |
| `settings` | Regras do cartão: tamanho do número, código de segurança e `bin` (prefixo que identifica a bandeira) |
| `additional_info_needed` | Dados extras que o pagador precisa informar |
| `min_allowed_amount`, `max_allowed_amount` | Faixa de valor aceita |
| `accreditation_time` | Prazo de crédito do valor, em minutos |
| `deferred_capture` | Se aceita captura posterior (`capture_mode = manual`): `supported`, `unsupported` ou `does_not_apply` |

O exemplo da documentação mostra `settings` e `financial_institutions` como objeto e `processing_modes` como texto,
mas a API devolve listas. Esta API aceita os dois formatos e sempre responde com listas, sem itens nulos.

**Erros específicos:** `provider_authentication_failed` (502) quando o Mercado Pago recusa o `MP_ACCESS_TOKEN`
(401 `unauthorized` ou códigos `1000`/`1001`); `404 not_found`.

### `GET /api/v1/identification-types`: listar os tipos de documento

Lista os tipos de documento aceitos no país da conta do `MP_ACCESS_TOKEN`, chamando o
[`GET /v1/identification_types`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/identification-types/get)
do Mercado Pago. Serve para montar o formulário do pagador: o `id` é o valor de `payer.identification.type` ao criar
a order, e `min_length`/`max_length` dizem o tamanho do número do documento. Não tem parâmetros nem corpo.

```powershell
curl http://localhost:8080/api/v1/identification-types
```

**Resposta (`200`):** uma lista, no formato do Mercado Pago.

```json
[
  { "id": "CPF", "name": "CPF", "type": "number", "min_length": 11, "max_length": 11 },
  { "id": "CNPJ", "name": "CNPJ", "type": "number", "min_length": 14, "max_length": 14 }
]
```

**Erros específicos:** `provider_authentication_failed` (502) quando o Mercado Pago recusa o `MP_ACCESS_TOKEN`
(código `1000`, credenciais obrigatórias, ou `1001`, public_key não encontrada); `404` com código `1004` quando não
há tipos de documento para o país.

## Erros

Todos os erros seguem o mesmo formato:

```json
{
  "message": "client_id e/ou client_secret inválidos. Confira o Client ID e o Client Secret nas credenciais de produção da aplicação.",
  "error": "invalid_client",
  "status": 400,
  "cause": []
}
```

**Erros de validação desta API.** São gerados antes de chamar o Mercado Pago e sempre retornam `400` com `error = invalid_request`:

| Situação | `message` |
|---|---|
| `grant_type` ausente | `grant_type é obrigatório` |
| `grant_type` desconhecido | `grant_type inválido. Valores aceitos: ...` |
| Credenciais ausentes no corpo | `client_id é obrigatório` / `client_secret é obrigatório` |
| `authorization_code` sem `code` ou `redirect_uri` | `code é obrigatório` / `redirect_uri é obrigatório` |
| `refresh_token` sem `refresh_token` | `refresh_token é obrigatório` |
| Order: `total_amount` diferente da soma dos pagamentos | `total_amount (50.00) deve ser igual à soma de transactions.payments[].amount (24.50)` |
| Order: Pix sem `external_reference`, Pix/boleto sem `payer.email` | `external_reference é obrigatório` / `payer.email é obrigatório para pagamentos com pix` |
| Order: cartão sem `token`, ou `token` fora de 32 a 33 caracteres | `payment_method.token é obrigatório` / `... deve ter entre 32 e 33 caracteres` |
| Order: `automatic` sem pagamentos, ou `manual` com pagamentos | `transactions.payments é obrigatório quando processing_mode = automatic` / `... deve ficar vazio ...` |
| Order: valor de enum desconhecido | `payment_method.type inválido: 'cash'. Valores aceitos: credit_card, debit_card, ticket, bank_transfer` |
| Order: valor monetário inválido | `total_amount deve ser um número, ex.: "24.50"` / `... aceita no máximo 2 casas decimais` |
| Transações: `payments` vazio ou com mais de um pagamento | `payments é obrigatório: ...` / `A order aceita no máximo 1 transação: envie apenas um pagamento em payments` |
| Atualização de transação: `payment_method` ausente ou sem nenhum campo; id da transação inválido | `payment_method precisa de ao menos um campo: ...` / `id da transação inválido: ...` |
| Consulta: id vazio ou com caracteres fora de letras, números, `-` e `_` | `id da order é obrigatório` / `id da order inválido: ...` |
| Busca: `begin_date`/`end_date` ausentes | `begin_date é obrigatório` / `end_date é obrigatório` |
| Busca: data fora do RFC 3339 | `begin_date deve estar no formato RFC 3339, ex.: 2025-01-01T00:00:00Z` |
| Busca: intervalo maior que 720 h, `begin_date` futura ou depois de `end_date`, `end_date` com mais de 5 anos | `O intervalo entre begin_date e end_date deve ser de no máximo 30 dias (720 horas)` / ... |
| Busca: `page` < 1, `page_size` fora de 1 a 100, `sort_by`/`sort_order` desconhecidos | `page_size deve estar entre 1 e 100` / `sort_order inválido: ...` |
| Parâmetro de URL com tipo errado (ex.: `page=abc`) | `Parâmetro page com valor inválido: 'abc'` |
| JSON malformado ou com tipo errado | `Corpo da requisição ausente ou JSON inválido.` (`error = json_syntax_error`) |

**Configuração ausente.** Criar ou buscar orders sem `MP_ACCESS_TOKEN` configurado retorna `500` com `error = missing_access_token`.

**Erros do Mercado Pago.** São repassados com o status original. Na API de orders, o código e a mensagem vêm da lista
`errors` da resposta, e a lista completa vai em `cause`. Quando o Mercado Pago devolve só o código, sem
`message`, a API preenche a mensagem com a descrição da documentação.

OAuth (`/api/v1/auth`):

| `error` | Status | Significado |
|---|---|---|
| `invalid_client` | 400 | `client_id` e/ou `client_secret` inválidos |
| `invalid_grant` | 400 | `code`/`refresh_token` inválido, expirado, revogado ou de outro client, ou `redirect_uri` diferente da configurada |
| `invalid_scope` | 400 | Escopo inválido (permitidos: `offline_access`, `write`, `read`) |
| `invalid_request` | 400 | Parâmetro obrigatório ausente, valor não suportado ou requisição malformada |
| `unsupported_grant_type` | 400 | `grant_type` não suportado |
| `forbidden` | 400 | Acesso não autorizado (por exemplo, token de outro usuário) |
| `unauthorized_client` | 400 | A aplicação não tem permissão do usuário para gerar o token |
| `local_rate_limited` | 429 | Limite de requisições atingido |
| `service_unavailable` | 503 | Falha de comunicação com o Mercado Pago (gerado por esta API) |

Orders (`/api/v1/orders/create`, `/api/v1/orders/{id}`, `/api/v1/orders/{id}/transactions`, `/api/v1/orders/{id}/transactions/{transactionId}` (PUT e DELETE), `/api/v1/orders/{id}/process`, `/api/v1/orders/{id}/capture`, `/api/v1/orders/{id}/cancel`, `/api/v1/orders/{id}/refund` e `/api/v1/orders/search`), principais códigos:

| `error` | Status | Significado |
|---|---|---|
| `required_properties`, `property_value`, `property_type`, `invalid_properties`... | 400 | Campo ausente ou inválido. Veja `cause` para os detalhes |
| `invalid_total_amount` | 400 | `total_amount` diferente da soma dos pagamentos |
| `required_search_params`, `invalid_search_params` | 400 | Busca: datas ausentes ou parâmetro inválido (formato, intervalo, paginação, ordenação, filtro). Ex.: `date range: maximum allowed is 1 month` |
| `invalid_path_param` | 400 | Consulta: o Mercado Pago recusou o id da order |
| `invalid_order_mode_for_operation` | 400 | Transações ou processamento: a order não está em modo `manual` |
| `exceeded_number_of_transactions` | 400 | Transações: a order aceita no máximo uma transação |
| `invalid_transaction_id` | 400 | Atualização ou remoção de transação: o Mercado Pago recusou o id da transação |
| `refund_amount_exceeds` | 400 | Reembolso: valor maior que o disponível |
| `order_not_found` | 404 | Consulta, processamento, captura, cancelamento, reembolso ou transações: order não encontrada |
| `transaction_not_found` | 404 | Reembolso parcial: transação não encontrada |
| `provider_authentication_failed` | 502 | O Mercado Pago recusou o `MP_ACCESS_TOKEN` do servidor (401 `invalid_credentials` ou 403 `forbidden`). O status e o código originais vêm em `cause` (`provider_status`, `provider_code`, `provider_message`). Veja abaixo |
| — | 402 | A order foi criada, mas alguma transação falhou. Veja `cause` |
| `cannot_capture_order`, `operation_not_supported` | 409 | Captura: a order não está em `action_required`/`waiting_capture` |
| `cannot_cancel_order`, `order_already_canceled` | 409 | Cancelamento: a order não está em `created`/`action_required` ou já foi cancelada |
| `order_already_refunded`, `cannot_refund_order`, `order_refund_already_in_process` | 409 | Reembolso: a order já foi reembolsada ou já há um reembolso total em andamento |
| `idempotency_key_already_used` | 409 | A `X-Idempotency-Key` já foi usada em outra order |
| `resource_locked` | 423 | Chave de idempotência bloqueada. Tente de novo depois |
| `too_many_requests`, `usage_quota_exceeded` | 429 | Limite atingido. Respeite o header `Retry-After` |
| `idempotency_validation_failed`, `internal_error` | 500 | Erro do Mercado Pago. Tente de novo |

Meios de pagamento (`/api/v1/payment-methods`): `provider_authentication_failed` (502) quando o Mercado Pago recusa o
`MP_ACCESS_TOKEN`, `404 not_found`, `missing_access_token` (500) e `service_unavailable` (503), como nas orders.

Tipos de documento (`/api/v1/identification-types`): `provider_authentication_failed` (502) quando o Mercado Pago
recusa o `MP_ACCESS_TOKEN` (`1000`, `1001`), `404` com código `1004`, `missing_access_token` (500) e `service_unavailable` (503).

## Credenciais do Mercado Pago

As credenciais ficam no [painel de desenvolvedor](https://www.mercadopago.com.br/developers/panel/app):
**Suas integrações → sua aplicação → Credenciais**.

| Credencial | Onde aparece | Para que serve |
|---|---|---|
| **Public Key** | Teste e produção | Frontend (inicializar SDKs, como o de cartões) |
| **Access Token** | Teste e produção | Backend: autentica as chamadas à API com `Authorization: Bearer <token>` |
| **Client ID** (N.º da aplicação) | Produção | OAuth (`client_id`) |
| **Client Secret** | Produção, depois de **Ativar ambiente de produção** | OAuth (`client_secret`) |

Pontos de atenção:

- **O Access Token não é o Client Secret.** Um Access Token tem o formato
  `APP_USR-<client_id>-<data MMddHH>-<hash>-<user_id>`. Enviá-lo como `client_secret` resulta em `invalid_client`.
- **Para testar, o `/api/v1/auth` não é necessário.** O Access Token das credenciais de teste já é um token pronto
  e vai direto no header `Authorization: Bearer <token>` das chamadas à API.
- O `/api/v1/auth` é útil com as credenciais de produção (Client ID e Client Secret), ou para obter tokens de outros
  vendedores pelo fluxo `authorization_code`.
- Usuário, senha e código de verificação da conta de teste servem para **entrar** na conta de teste (comprador ou vendedor),
  não para chamar a API.
- **Orders no sandbox:** a referência do `POST /v1/orders` diz que o erro `401 invalid_credentials` significa que
  credenciais de teste não são aceitas, e que no sandbox se usam **usuários de teste com credenciais de produção**.
  Se a order falhar com esse erro (aqui, `502 provider_authentication_failed` com `provider_code = invalid_credentials`),
  use o Access Token de produção de uma conta de teste.
- **Por que 502 e não 401?** As orders usam a credencial do servidor, não uma enviada pelo cliente desta API.
  Uma recusa dessa credencial é falha de configuração do servidor; repassar 401 faria o cliente achar que a
  credencial *dele* está errada. A recusa também é registrada no log com nível `ERROR`.

## Arquitetura

O projeto segue a **Clean Architecture**: as dependências apontam sempre para dentro.

```
presentation ──┐
               ├──► application ──► domain
infrastructure ┘
```

```
src/main/java/io/github/jefersonrodrigal/checkouttransparente/
├── domain/                       Regras de negócio. Java puro, sem framework.
│   ├── model/
│   │   ├── auth/createandrefreshtoken/   GrantType, OAuthCredentials, OAuthTokenRequest, AccessToken
│   │   ├── orders/createorder/          NewOrder (regras da order), Order (resultado), Payer, Address, PaymentRequest,
│   │   │                             PaymentMethod, OrderItem, OrderConfig, IdempotencyKey, Amounts, enums
│   │   ├── orders/addtransaction/      NewTransactions (um pagamento por order, regras de PaymentRequest)
│   │   ├── orders/updatetransaction/   TransactionId, PaymentMethodUpdate (campos opcionais, ao menos um)
│   │   ├── orders/getorder/             OrderId (validação do id), OrderDetails (order completa da consulta)
│   │   ├── orders/refundorder/         RefundRequest (total ou parcial, no máximo uma transação), OrderRefund (resultado)
│   │   ├── orders/searchorder/          OrderSearchCriteria (filtros e regras), OrderSearchResult, FoundOrder, SortBy, SortOrder
│   │   ├── identificationtypes/        IdentificationType (tipo de documento e tamanho do número)
│   │   └── paymentmethods/             AvailablePaymentMethod (meio de pagamento, regras do cartão, limites)
│   └── exception/                DomainException, InvalidTokenRequestException, InvalidOrderException
├── application/                  Casos de uso e portas. Java puro.
│   ├── port/out/                 OAuthTokenGateway, OrderGateway, PaymentMethodGateway, IdentificationTypeGateway (interfaces implementadas pela infraestrutura)
│   ├── usecase/                  auth/CreateOrRefreshTokenUseCase; orders/CreateOrderUseCase, GetOrderUseCase,
│   │                             AddTransactionsUseCase, UpdateTransactionUseCase, DeleteTransactionUseCase,
│   │                             ProcessOrderUseCase, CaptureOrderUseCase, CancelOrderUseCase,
│   │                             RefundOrderUseCase, SearchOrdersUseCase;
│   │                             paymentmethods/ListPaymentMethodsUseCase;
│   │                             identificationtypes/ListIdentificationTypesUseCase
│   ├── dto/                      CreateTokenCommand, CreatedOrder, AddedTransactions, UpdatedTransaction, ProcessedOrder
│   └── exception/                PaymentProviderException
├── infrastructure/               Detalhes técnicos: Spring, HTTP, Mercado Pago.
│   ├── config/                   MercadoPagoProperties, MercadoPagoClientConfig (RestClient), UseCaseConfig
│   └── mercadopago/              MercadoPagoOAuthGateway, MercadoPagoOrderGateway, MercadoPagoPaymentMethodGateway,
│       │                         MercadoPagoIdentificationTypeGateway,
│       │                         ServerCredentialCalls (chamadas com o MP_ACCESS_TOKEN), MercadoPagoErrors (tradução de erros),
│       │                         OAuthErrorDescriptions, OrderErrorDescriptions, PaymentMethodErrorDescriptions,
│       │                         IdentificationTypeErrorDescriptions
│       ├── payload/              MpTokenRequest/Response, MpOrderRequest/Response, MpOrderDetailsResponse, MpOrderSearchResponse, MpTransactionsResponse, MpTransactionUpdate, MpOrderRefund, MpPaymentMethodResponse, MpIdentificationTypeResponse, MpErrorResponse (formato do Mercado Pago)
│       └── mapper/               MpTokenMapper, MpOrderMapper, MpPaymentMethodMapper, MpIdentificationTypeMapper (domínio ↔ formato do Mercado Pago)
└── presentation/                 Entrada HTTP desta API.
    ├── controllers/              oauth/OAuthController, orders/OrderController (+ OrderExamples),
    │                             paymentmethods/PaymentMethodController,
    │                             identificationtypes/IdentificationTypeController
    ├── request/                  Contrato de entrada desta API (DTOs)
    ├── response/                 Contrato de saída desta API (DTOs)
    ├── mappers/                  OAuthDtoMapper, OrderDtoMapper, PaymentMethodDtoMapper, IdentificationTypeDtoMapper (DTO ↔ aplicação/domínio)
    ├── docs/                     OpenApiConfig (metadados, grupos, ordem e erros do Swagger), ApiTags, SwaggerThemeTransformer
    └── handlers/                 GlobalExceptionHandler
```

**Responsabilidades**

| Camada | Pode depender de | Não pode depender de |
|---|---|---|
| `domain` | — | `application`, `infrastructure`, `presentation`, Spring, Jackson |
| `application` | `domain` | `infrastructure`, `presentation`, Spring, Jackson |
| `infrastructure` | `application`, `domain` | `presentation` |
| `presentation` | `application`, `domain` | `infrastructure` |

**Fluxo de uma requisição**

1. O `OAuthController` recebe o JSON e o `OAuthDtoMapper` o converte em `CreateTokenCommand`.
2. O `CreateOrRefreshTokenUseCase` monta o `OAuthTokenRequest` com as credenciais do corpo, e ele valida as regras
   de cada fluxo.
3. A porta `OAuthTokenGateway` é implementada pelo `MercadoPagoOAuthGateway`, que converte o pedido para o formato do
   Mercado Pago e chama `POST /oauth/token`.
4. Erros do Mercado Pago viram `PaymentProviderException`, e erros de regra viram `DomainException`.
   O `GlobalExceptionHandler` transforma os dois no formato de erro desta API.

As orders seguem o mesmo caminho: `OrderController` → `OrderDtoMapper`, que monta um `NewOrder`. O domínio valida as
regras da documentação ao montar os objetos. Depois vêm o `CreateOrderUseCase`, que define a chave de idempotência, a
porta `OrderGateway` e o `MercadoPagoOrderGateway`, que chama `POST /v1/orders` com `Bearer` e `X-Idempotency-Key`.
A consulta por id usa o `GetOrderUseCase`, que valida o `OrderId`, e o gateway chama `GET /v1/orders/{id}`.
O `MpOrderDetailsResponse` reaproveita o mapeamento da criação para os campos comuns.
A inclusão de transações usa o `AddTransactionsUseCase` (valida id, corpo e chave) e chama
`POST /v1/orders/{id}/transactions` com `{"payments": [...]}` no formato da criação.
A atualização de transação usa o `UpdateTransactionUseCase` (valida os dois ids, o corpo e a chave) e chama
`PUT /v1/orders/{id}/transactions/{transaction_id}` só com os campos informados.
A remoção de transação usa o `DeleteTransactionUseCase` (valida os dois ids) e chama `DELETE` no mesmo caminho;
o Mercado Pago responde 204 e esta API também.
O processamento usa o `ProcessOrderUseCase` (valida o id e define a chave de idempotência) e chama
`POST /v1/orders/{id}/process` sem corpo; a resposta tem o formato da consulta.
O cancelamento usa o `CancelOrderUseCase` da mesma forma e chama `POST /v1/orders/{id}/cancel` sem corpo.
A captura usa o `CaptureOrderUseCase` da mesma forma e chama `POST /v1/orders/{id}/capture` sem corpo.
O reembolso usa o `RefundOrderUseCase`: sem pedido, monta um `RefundRequest` total (sem transações), que vai ao
Mercado Pago sem corpo; o parcial vai como `{"transactions":[{"id","amount"}]}`. A resposta vira `OrderRefund`.

Os meios de pagamento seguem o mesmo caminho: `PaymentMethodController` → `ListPaymentMethodsUseCase` → porta
`PaymentMethodGateway` → `MercadoPagoPaymentMethodGateway`, que chama `GET /v1/payment_methods` com `Bearer`.
Os tipos de documento seguem o mesmo desenho: `IdentificationTypeController` → `ListIdentificationTypesUseCase` →
`IdentificationTypeGateway` → `MercadoPagoIdentificationTypeGateway` (`GET /v1/identification_types`).
Os gateways que usam o `MP_ACCESS_TOKEN` compartilham o `ServerCredentialCalls`: token ausente, tradução de erros,
401/403 → 502 e falha de rede → 503.
A busca segue o mesmo caminho: `OrderDtoMapper` monta o `OrderSearchCriteria` (regras fixas), o `SearchOrdersUseCase`
valida as regras que dependem da data atual e o `MercadoPagoOrderGateway` chama `GET /v1/orders` com os filtros na query string.
As orders não têm um "command" separado: a apresentação monta direto os objetos do domínio, o que a regra de dependência
permite. Assim o formato da order não é repetido mais uma vez.

Os casos de uso não têm anotações do Spring. A ligação com as implementações fica em
[`UseCaseConfig`](src/main/java/io/github/jefersonrodrigal/checkouttransparente/infrastructure/config/UseCaseConfig.java).

## Testes

```powershell
.\mvnw.cmd test
```

| Teste | O que verifica |
|---|---|
| `CreateOrRefreshTokenUseCaseTest` | Regras do caso de uso: credenciais obrigatórias no corpo, validação de cada fluxo e `grant_type` inválido. Sem Spring e sem rede. |
| `MercadoPagoOAuthGatewayTest` | Corpo enviado ao Mercado Pago (snake_case, `test_token` como texto), leitura da resposta e tradução de erros, contra um servidor HTTP local simulado |
| `NewOrderTest` | Regras da order: soma dos valores, modos `automatic` e `manual`, exigências de Pix, boleto e cartão, 3DS, `external_reference`, valores monetários e chave de idempotência |
| `CreateOrderUseCaseTest` | Uso da chave enviada pelo cliente ou geração de um UUID |
| `OrderIdTest` | Id obrigatório e rejeição de caracteres que mudariam a URL (`/`, `..`, espaço, `?`) |
| `GetOrderUseCaseTest` | Consulta pelo id e id inválido sem chamar o gateway |
| `NewTransactionsTest` | Transações: pagamento obrigatório, no máximo um, sem itens nulos |
| `AddTransactionsUseCaseTest` | Chave enviada ou gerada, e id/corpo/chave inválidos sem chamar o gateway |
| `PaymentMethodUpdateTest` | Atualização de transação: ao menos um campo, formatos (token, parcelas, descrição) e `TransactionId` |
| `UpdateTransactionUseCaseTest` | Chave enviada ou gerada, e ids/corpo inválidos sem chamar o gateway |
| `DeleteTransactionUseCaseTest` | Remoção pelos dois ids e ids inválidos sem chamar o gateway |
| `ProcessOrderUseCaseTest` | Chave enviada pelo cliente ou UUID gerado, e id/chave inválidos sem chamar o gateway |
| `CaptureOrderUseCaseTest` | Chave enviada pelo cliente ou UUID gerado, e id/chave inválidos sem chamar o gateway |
| `RefundOrderUseCaseTest` | Reembolso total sem pedido, parcial com transação e valor, chave do cliente ou UUID gerado, e id/chave inválidos sem chamar o gateway |
| `RefundRequestTest` | Sem transações = total, no máximo uma transação, item com id e valor maior que zero |
| `CancelOrderUseCaseTest` | Chave enviada pelo cliente ou UUID gerado, e id/chave inválidos sem chamar o gateway |
| `OrderSearchCriteriaTest` | Regras da busca: datas obrigatórias, RFC 3339, intervalo de 720 h (também com fusos diferentes), data futura, limite de 5 anos, paginação, `external_reference`, `type` e ordenação |
| `SearchOrdersUseCaseTest` | Validação com data atual fixa antes de chamar o gateway |
| `MercadoPagoIdentificationTypeGatewayTest` | `GET /v1/identification_types` com `Bearer`, leitura da lista (itens nulos e campos novos ignorados), lista vazia, `1000` (401) → 502, `1004` (404) com a descrição da documentação, falta de `MP_ACCESS_TOKEN` e 503 sem conexão |
| `ListIdentificationTypesUseCaseTest` | Devolve a lista do gateway e propaga os erros do provedor |
| `IdentificationTypeTest` | Tamanho do número do documento dentro dos limites; limites ausentes não restringem |
| `MercadoPagoPaymentMethodGatewayTest` | `GET /v1/payment_methods` com `Bearer`, leitura do exemplo da documentação (objeto/texto no lugar de listas, `[null]`, id numérico) e do formato real (listas, `bin`, campos novos), lista vazia, 401 → 502, `404 not_found`, falta de `MP_ACCESS_TOKEN` e 503 sem conexão |
| `ListPaymentMethodsUseCaseTest` | Devolve a lista do gateway e propaga os erros do provedor |
| `AvailablePaymentMethodTest` | Listas ausentes viram vazias e itens nulos são descartados |
| `MercadoPagoOrderGatewayTest` | Headers `Authorization` e `X-Idempotency-Key`, corpo no formato do Mercado Pago (valores como texto, campos nulos omitidos, sem `transactions` em `manual`), leitura da resposta Pix, tradução da lista `errors`, 401/403 do Mercado Pago convertidos em `502 provider_authentication_failed` e falta de `MP_ACCESS_TOKEN`. Na busca: query string (datas em UTC, só filtros informados), leitura do exemplo da documentação (`paging` como texto, pagamentos nulos), `invalid_search_params` e 401 → 502. Na consulta: caminho `/v1/orders/{id}`, leitura do exemplo da documentação (chargebacks, itens com `warranty` em texto, `config`), `404 order_not_found` e 403 → 502. No processamento: `POST /v1/orders/{id}/process` sem corpo com `X-Idempotency-Key`, `invalid_order_mode_for_operation`, 402 preservado. Nas transações: caminho, header, corpo `{"payments":[...]}`, leitura da resposta e `exceeded_number_of_transactions`. Na atualização: `PUT` no caminho com os dois ids, corpo só com os campos informados, leitura da resposta e `invalid_transaction_id`. Na remoção: `DELETE` com 204 sem corpo, sem chave de idempotência, `order_not_found` e `invalid_transaction_id`. No cancelamento: `POST /v1/orders/{id}/cancel` sem corpo com `X-Idempotency-Key`, leitura do exemplo da documentação, `cannot_cancel_order` e `order_already_canceled`. Na captura: `POST /v1/orders/{id}/capture` sem corpo com `X-Idempotency-Key`, leitura da resposta parcial da documentação, `cannot_capture_order` e 402 preservado. No reembolso: corpo parcial `{"transactions":[...]}` com valor formatado, reembolso total sem corpo, leitura do exemplo da documentação, `refund_amount_exceeds` e `order_already_refunded` |
| `OpenApiSchemaTest` | Sobe a aplicação e confere o Swagger: schemas sem nomes colidindo, exemplos de `/orders/create` válidos, parâmetros de `/orders/search`, credenciais OAuth obrigatórias e erros 400 locais (`/auth` sem `client_id`, busca sem `begin_date` ou com `page=abc`) |
| `OrderDocExampleTest` | O exemplo da documentação do `POST /v1/orders` é lido sem perder campos e gera o mesmo corpo |
| `DotEnvConfigTest` | Importação do `.env` e leitura do formato `CHAVE=valor` |
| `ArchitectureTest` | A regra de dependência entre as camadas: falha se uma camada importar o que não deve |
| `CheckoutTransparenteApplicationTests` | O contexto do Spring sobe |

Os testes não chamam a API real do Mercado Pago.

## Como adicionar um novo recurso

Use as orders como modelo:

1. **domain/model/<Recurso>**: os objetos do negócio e as regras deles (como `CreateOrder/NewOrder`).
2. **application/port/out**: uma interface própria (como `OrderGateway`). Evite uma interface "cliente da API"
   com todos os endpoints.
3. **application/usecase**: o caso de uso (como `CreateOrderUseCase`), registrado no `UseCaseConfig`.
4. **infrastructure/mercadopago**: o adaptador que implementa a interface, com os payloads `Mp*` e o mapper.
   Chamadas autenticadas enviam `Authorization: Bearer <access token>`.
5. **presentation**: o controller, os DTOs de entrada e saída e o mapper.
6. **Testes**: um teste unitário do caso de uso e um teste do adaptador contra um servidor simulado.
   O `ArchitectureTest` já cobre as camadas novas.

## Referências

- [Credenciais](https://www.mercadopago.com.br/developers/pt/docs/your-integrations/credentials)
- [Obter Access Token (OAuth)](https://www.mercadopago.com.br/developers/pt/docs/security/oauth/creation)
- [Referência do `POST /oauth/token`](https://www.mercadopago.com.br/developers/pt/reference/authentication/oauth/_oauth_token/post)
- [Contas de teste](https://www.mercadopago.com.br/developers/pt/docs/your-integrations/test/accounts)
- [Referência do `POST /v1/orders`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/create-order/post)
- [Referência do `GET /v1/orders/{id}` (consulta)](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/get-order/get)
- [Referência do `POST /v1/orders/{order_id}/transactions`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/add-transaction-order/post)
- [Referência do `PUT /v1/orders/{order_id}/transactions/{transaction_id}`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/update-transaction-order/put)
- [Referência do `DELETE /v1/orders/{order_id}/transactions/{transaction_id}`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/delete-transaction-order/delete)
- [Referência do `POST /v1/orders/{order_id}/process`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/process-order/post)
- [Referência do `POST /v1/orders/{order_id}/capture`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/capture-order/post)
- [Referência do `POST /v1/orders/{order_id}/cancel`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/cancel-order/post)
- [Referência do `POST /v1/orders/{order_id}/refund`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/refund-order/post)
- [Referência do `GET /v1/orders` (busca)](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/search-order/get)
- [Referência do `GET /v1/payment_methods`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/payment-methods/get)
- [Referência do `GET /v1/identification_types`](https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/identification-types/get)

## Licença

Este projeto é distribuído sob uma **licença proprietária — todos os direitos reservados**. O código pode ser
consultado e estudado, mas não pode ser usado, copiado, modificado ou distribuído sem autorização prévia e por escrito
do titular. Veja os termos completos em [LICENSE.md](LICENSE.md).
