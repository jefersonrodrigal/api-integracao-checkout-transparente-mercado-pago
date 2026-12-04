package io.github.jefersonrodrigal.checkouttransparente.presentation.controllers.orders;

/**
 * Corpos de exemplo do POST /api/v1/orders exibidos no Swagger ("Examples" no Try it out).
 * Todos passam nas validações do domínio (NewOrder, PaymentMethod, Address, OrderConfig...);
 * o OrderSwaggerExamplesTest garante isso. Valores são fictícios.
 */
final class OrderExamples {

    private OrderExamples() {
    }

    /** Pix: exige payer.email e external_reference; total_amount = soma dos pagamentos. */
    static final String PIX = """
            {
              "external_reference": "pedido_pix_0001",
              "total_amount": "100.00",
              "processing_mode": "automatic",
              "description": "Pedido de teste via Pix",
              "payer": {
                "email": "comprador@example.com",
                "first_name": "Joao",
                "last_name": "Silva",
                "identification": { "type": "CPF", "number": "19119119100" }
              },
              "transactions": {
                "payments": [
                  {
                    "amount": "100.00",
                    "payment_method": { "id": "pix", "type": "bank_transfer" },
                    "expiration_time": "P1D"
                  }
                ]
              },
              "items": [
                { "title": "Camiseta", "unit_price": "50.00", "quantity": 2, "external_code": "CAM-001" }
              ]
            }""";

    /**
     * Cartão de crédito: o token (32 a 33 caracteres) vem do CardForm / SDK JS do Mercado Pago no frontend,
     * gerado com a Public Key. O valor abaixo só passa na validação local; o Mercado Pago o recusa.
     */
    static final String CARTAO = """
            {
              "external_reference": "pedido_cartao_0001",
              "total_amount": "24.50",
              "processing_mode": "automatic",
              "capture_mode": "automatic",
              "description": "Smartphone",
              "payer": {
                "email": "comprador@example.com",
                "entity_type": "individual",
                "first_name": "Joao",
                "last_name": "Silva",
                "identification": { "type": "CPF", "number": "19119119100" },
                "phone": { "area_code": "11", "number": "98765-4321" },
                "address": {
                  "zip_code": "06233-903", "street_name": "Rua Teste", "street_number": "3003",
                  "neighborhood": "Bonfim", "city": "Osasco", "state": "SP", "complement": "Apto 303"
                }
              },
              "transactions": {
                "payments": [
                  {
                    "amount": "24.50",
                    "payment_method": {
                      "id": "visa",
                      "type": "credit_card",
                      "token": "SUBSTITUA_PELO_TOKEN_DO_CARDFORM",
                      "installments": 1,
                      "statement_descriptor": "Minha Loja"
                    }
                  }
                ]
              },
              "items": [
                {
                  "title": "Smartphone", "unit_price": "24.50", "quantity": 1,
                  "description": "Smartphone", "external_code": "1234", "category_id": "MLB1055", "warranty": true
                }
              ],
              "config": {
                "location": { "state_id": "BR-SP" },
                "online": { "transaction_security": { "validation": "on_fraud_risk", "liability_shift": "required" } }
              }
            }""";

    /** Boleto: exige payer.email; o Mercado Pago também usa nome, CPF e endereço do pagador no boleto. */
    static final String BOLETO = """
            {
              "external_reference": "pedido_boleto_0001",
              "total_amount": "150.00",
              "processing_mode": "automatic",
              "payer": {
                "email": "comprador@example.com",
                "first_name": "Joao",
                "last_name": "Silva",
                "identification": { "type": "CPF", "number": "19119119100" },
                "address": {
                  "zip_code": "06233-903", "street_name": "Rua Teste", "street_number": "3003",
                  "neighborhood": "Bonfim", "city": "Osasco", "state": "SP"
                }
              },
              "transactions": {
                "payments": [
                  {
                    "amount": "150.00",
                    "payment_method": { "id": "boleto", "type": "ticket" },
                    "expiration_time": "P3D"
                  }
                ]
              }
            }""";

    /** Manual: sem transactions (os pagamentos são adicionados depois); expiration_time da order permitido. */
    static final String MANUAL = """
            {
              "external_reference": "pedido_manual_0001",
              "total_amount": "80.00",
              "processing_mode": "manual",
              "expiration_time": "PT2H",
              "description": "Order criada para receber pagamentos depois",
              "payer": { "email": "comprador@example.com" }
            }""";

    // ---------- POST /api/v1/orders/{id}/transactions (order em modo manual; o valor deve somar o total_amount) ----------

    /** Pix para a order do exemplo MANUAL (total_amount 80.00). */
    static final String TRANSACTION_PIX = """
            {
              "payments": [
                { "amount": "80.00", "payment_method": { "id": "pix", "type": "bank_transfer" } }
              ]
            }""";

    static final String TRANSACTION_CARTAO = """
            {
              "payments": [
                {
                  "amount": "80.00",
                  "payment_method": {
                    "id": "visa",
                    "type": "credit_card",
                    "token": "SUBSTITUA_PELO_TOKEN_DO_CARDFORM",
                    "installments": 1,
                    "statement_descriptor": "Minha Loja"
                  }
                }
              ]
            }""";

    static final String TRANSACTION_BOLETO = """
            {
              "payments": [
                { "amount": "80.00", "payment_method": { "id": "boleto", "type": "ticket" } }
              ]
            }""";

    // ---------- PUT /api/v1/orders/{id}/transactions/{transactionId} (só os campos que mudam) ----------

    static final String UPDATE_TRANSACTION_CARTAO = """
            {
              "payment_method": {
                "id": "master",
                "type": "credit_card",
                "token": "SUBSTITUA_PELO_TOKEN_DO_CARDFORM",
                "installments": 3,
                "statement_descriptor": "Minha Loja"
              }
            }""";

    static final String UPDATE_TRANSACTION_PARCELAS = """
            {
              "payment_method": { "installments": 6 }
            }""";

    /** Reembolso parcial: a transação e o valor a devolver (no máximo um item). */
    static final String REFUND_PARCIAL = """
            {
              "transactions": [
                { "id": "PAY01J67CQQH5904WDBVZEM4JMEP3", "amount": "10.00" }
              ]
            }""";

    /** Reembolso total enviado com corpo: equivale a não enviar corpo. */
    static final String REFUND_TOTAL = """
            {}""";
}
