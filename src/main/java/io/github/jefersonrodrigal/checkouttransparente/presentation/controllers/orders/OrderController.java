package io.github.jefersonrodrigal.checkouttransparente.presentation.controllers.orders;

import io.github.jefersonrodrigal.checkouttransparente.presentation.docs.ApiTags;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.github.jefersonrodrigal.checkouttransparente.application.dto.AddedTransactions;
import io.github.jefersonrodrigal.checkouttransparente.application.dto.CanceledOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.dto.CapturedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.dto.CreatedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.dto.UpdatedTransaction;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.UpdateTransactionUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.DeleteTransactionUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.AddTransactionsUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CancelOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CaptureOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CreateOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.GetOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.ProcessOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.dto.ProcessedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.dto.RefundedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.RefundOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.RefundOrderRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.RefundResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.SearchOrdersUseCase;
import io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.OrderDtoMapper;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.AddTransactionsRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.CreateOrderRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.UpdateTransactionRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.TransactionUpdateResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.OrderDetailsResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.OrderResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.OrderSearchResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.TransactionsResponseDTO;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = ApiTags.ORDERS)
@RestController
@RequestMapping("/api/v1")
public class OrderController {

    static final String IDEMPOTENCY_HEADER = "X-Idempotency-Key";

    private final CreateOrderUseCase createOrder;
    private final SearchOrdersUseCase searchOrders;
    private final GetOrderUseCase getOrder;
    private final ProcessOrderUseCase processOrder;
    private final CancelOrderUseCase cancelOrder;
    private final CaptureOrderUseCase captureOrder;
    private final RefundOrderUseCase refundOrder;
    private final AddTransactionsUseCase addTransactions;
    private final UpdateTransactionUseCase updateTransaction;
    private final DeleteTransactionUseCase deleteTransaction;

    public OrderController(CreateOrderUseCase createOrder, SearchOrdersUseCase searchOrders, GetOrderUseCase getOrder,
                           ProcessOrderUseCase processOrder,
                           CancelOrderUseCase cancelOrder,
                           CaptureOrderUseCase captureOrder,
                           RefundOrderUseCase refundOrder,
                           AddTransactionsUseCase addTransactions,
                           UpdateTransactionUseCase updateTransaction,
                           DeleteTransactionUseCase deleteTransaction) {
        this.createOrder = createOrder;
        this.searchOrders = searchOrders;
        this.getOrder = getOrder;
        this.processOrder = processOrder;
        this.cancelOrder = cancelOrder;
        this.captureOrder = captureOrder;
        this.refundOrder = refundOrder;
        this.addTransactions = addTransactions;
        this.updateTransaction = updateTransaction;
        this.deleteTransaction = deleteTransaction;
    }

    /**
     * Cria uma order de pagamento (cartão, Pix, boleto) no Mercado Pago.
     * Envie X-Idempotency-Key para poder repetir a requisição com segurança; se omitido, um UUID é gerado
     * e devolvido no mesmo header da resposta.
     */
    @Operation(summary = "Criar order",
            description = "Cria uma order de pagamento online (cartão, Pix ou boleto). Em processing_mode = automatic o Mercado Pago processa na hora; em manual a order fica created e as transações são adicionadas depois. Escolha um corpo pronto em Examples.")
    @PostMapping("/orders/create")
    public ResponseEntity<OrderResponseDTO> createOrder(
            @RequestHeader(value = IDEMPOTENCY_HEADER, required = false) String idempotencyKey,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CreateOrderRequestDTO.class),
                            examples = {
                                    @ExampleObject(name = "pix", summary = "Pix (pronto para testar)",
                                            value = OrderExamples.PIX),
                                    @ExampleObject(name = "cartao", summary = "Cartão de crédito (troque o token)",
                                            description = "O token deve ser gerado no frontend pelo CardForm/SDK JS "
                                                    + "do Mercado Pago com a Public Key. O valor do exemplo só passa "
                                                    + "na validação local.",
                                            value = OrderExamples.CARTAO),
                                    @ExampleObject(name = "boleto", summary = "Boleto", value = OrderExamples.BOLETO),
                                    @ExampleObject(name = "manual", summary = "Modo manual (sem pagamentos)",
                                            value = OrderExamples.MANUAL)
                            }))
            @RequestBody CreateOrderRequestDTO request) {
        CreatedOrder created = createOrder.execute(OrderDtoMapper.toDomain(request), idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(IDEMPOTENCY_HEADER, created.idempotencyKey())
                .body(OrderDtoMapper.toResponse(created.order()));
    }

    /**
     * Busca orders por período de criação e filtros (GET /v1/orders do Mercado Pago).
     * begin_date e end_date são obrigatórios (RFC 3339), com intervalo de até 30 dias.
     */
    @Operation(summary = "Buscar orders",
            description = "Busca orders por intervalo de datas (begin_date e end_date obrigatórios, até 30 dias) e filtros opcionais, com paginação e ordenação.")
    @GetMapping("/orders/search")
    public ResponseEntity<OrderSearchResponseDTO> searchOrders(
            @Parameter(description = "Início do período de criação (RFC 3339). Não pode estar no futuro.",
                    required = true, example = "2026-11-20T00:00:00Z")
            @RequestParam(value = "begin_date", required = false) String beginDate,
            @Parameter(description = "Fim do período (RFC 3339). Até 30 dias (720 h) após begin_date e no máximo 5 anos atrás.",
                    required = true, example = "2026-12-04T23:59:59Z")
            @RequestParam(value = "end_date", required = false) String endDate,
            @Parameter(description = "Até 64 caracteres: letras, números, '-' e '_'")
            @RequestParam(value = "external_reference", required = false) String externalReference,
            @Parameter(description = "Tipo da order. Único valor: online")
            @RequestParam(value = "type", required = false) String type,
            @Parameter(description = "Ex.: created, processed, action_required, failed, processing, refunded, canceled")
            @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "Ex.: accredited, waiting_capture, waiting_transfer, expired...")
            @RequestParam(value = "status_detail", required = false) String statusDetail,
            @Parameter(description = "Ex.: pix, boleto, visa, master")
            @RequestParam(value = "payment_method_id", required = false) String paymentMethodId,
            @Parameter(description = "Ex.: bank_transfer, ticket, credit_card, debit_card")
            @RequestParam(value = "payment_method_type", required = false) String paymentMethodType,
            @Parameter(description = "Página (mínimo 1)")
            @RequestParam(value = "page", required = false) Integer page,
            @Parameter(description = "Resultados por página: 1 a 100 (padrão do Mercado Pago: 20)")
            @RequestParam(value = "page_size", required = false) Integer pageSize,
            @Parameter(description = "created_date (padrão) ou last_updated_date")
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @Parameter(description = "asc ou desc (padrão)")
            @RequestParam(value = "sort_order", required = false) String sortOrder) {
        var criteria = OrderDtoMapper.toSearchCriteria(beginDate, endDate, externalReference, type, status,
                statusDetail, paymentMethodId, paymentMethodType, page, pageSize, sortBy, sortOrder);
        return ResponseEntity.ok(OrderDtoMapper.toSearchResponse(searchOrders.execute(criteria)));
    }

    /**
     * Consulta todos os dados de uma order pelo id devolvido na criação (GET /v1/orders/{id} do Mercado Pago).
     * Order inexistente: 404 order_not_found.
     */
    @Operation(summary = "Consultar order",
            description = "Devolve a order completa: status, pagamentos, itens, chargebacks e configuração.")
    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDetailsResponseDTO> getOrder(
            @Parameter(description = "Id da order, devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id) {
        return ResponseEntity.ok(OrderDtoMapper.toDetailsResponse(getOrder.execute(id)));
    }

    /**
     * Processa uma order criada com processing_mode = manual (POST /v1/orders/{order_id}/process do Mercado Pago).
     * Sem corpo. Envie X-Idempotency-Key para repetir com segurança; se omitido, um UUID é gerado e devolvido no header.
     */
    @Operation(summary = "Processar order manual",
            description = "Processa uma order criada com processing_mode = manual e a transação dela. Sem corpo.")
    @PostMapping("/orders/{id}/process")
    public ResponseEntity<OrderDetailsResponseDTO> processOrder(
            @Parameter(description = "Id da order, devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id,
            @Parameter(description = "Chave de idempotência (1 a 128 caracteres). Se omitida, um UUID é gerado e devolvido no header da resposta.")
            @RequestHeader(value = IDEMPOTENCY_HEADER, required = false) String idempotencyKey) {
        ProcessedOrder processed = processOrder.execute(id, idempotencyKey);
        return ResponseEntity.ok()
                .header(IDEMPOTENCY_HEADER, processed.idempotencyKey())
                .body(OrderDtoMapper.toDetailsResponse(processed.order()));
    }

    /**
     * Cancela uma order e suas transações (POST /v1/orders/{order_id}/cancel do Mercado Pago).
     * Só orders com status created ou action_required podem ser canceladas. Sem corpo.
     * Envie X-Idempotency-Key para repetir com segurança; se omitido, um UUID é gerado e devolvido no header.
     */
    @Operation(summary = "Cancelar order",
            description = "Cancela a order e as transações. Só orders em created ou action_required. Sem corpo.")
    @PostMapping("/orders/{id}/cancel")
    public ResponseEntity<OrderDetailsResponseDTO> cancelOrder(
            @Parameter(description = "Id da order, devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id,
            @Parameter(description = "Chave de idempotência (1 a 128 caracteres). Se omitida, um UUID é gerado e devolvido no header da resposta.")
            @RequestHeader(value = IDEMPOTENCY_HEADER, required = false) String idempotencyKey) {
        CanceledOrder canceled = cancelOrder.execute(id, idempotencyKey);
        return ResponseEntity.ok()
                .header(IDEMPOTENCY_HEADER, canceled.idempotencyKey())
                .body(OrderDtoMapper.toDetailsResponse(canceled.order()));
    }

    /**
     * Captura totalmente uma order autorizada (POST /v1/orders/{order_id}/capture do Mercado Pago).
     * Só orders criadas com capture_mode = manual, em status action_required e status_detail waiting_capture. Sem corpo.
     * Envie X-Idempotency-Key para repetir com segurança; se omitido, um UUID é gerado e devolvido no header.
     */
    @Operation(summary = "Capturar order autorizada",
            description = "Captura totalmente uma order criada com capture_mode = manual, em action_required/waiting_capture. Sem corpo.")
    @PostMapping("/orders/{id}/capture")
    public ResponseEntity<OrderDetailsResponseDTO> captureOrder(
            @Parameter(description = "Id da order, devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id,
            @Parameter(description = "Chave de idempotência (1 a 128 caracteres). Se omitida, um UUID é gerado e devolvido no header da resposta.")
            @RequestHeader(value = IDEMPOTENCY_HEADER, required = false) String idempotencyKey) {
        CapturedOrder captured = captureOrder.execute(id, idempotencyKey);
        return ResponseEntity.ok()
                .header(IDEMPOTENCY_HEADER, captured.idempotencyKey())
                .body(OrderDtoMapper.toDetailsResponse(captured.order()));
    }

    /**
     * Reembolsa uma order, total ou parcialmente (POST /v1/orders/{order_id}/refund do Mercado Pago).
     * Sem corpo (ou sem transactions): reembolso total. Para reembolso parcial, envie a transação e o valor.
     * Envie X-Idempotency-Key para repetir com segurança; se omitido, um UUID é gerado e devolvido no header.
     */
    @Operation(summary = "Reembolsar order",
            description = "Sem corpo: reembolso total. Com uma transação e o valor: reembolso parcial. Responde 201 com os reembolsos criados.")
    @PostMapping("/orders/{id}/refund")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Reembolso criado")
    public ResponseEntity<RefundResponseDTO> refundOrder(
            @Parameter(description = "Id da order, devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id,
            @Parameter(description = "Chave de idempotência (1 a 128 caracteres). Se omitida, um UUID é gerado e devolvido no header da resposta.")
            @RequestHeader(value = IDEMPOTENCY_HEADER, required = false) String idempotencyKey,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = false,
                    description = "Omita o corpo para reembolso total.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RefundOrderRequestDTO.class),
                            examples = {
                                    @ExampleObject(name = "parcial", summary = "Reembolso parcial de uma transação",
                                            description = "Troque o id pelo do pagamento da order.",
                                            value = OrderExamples.REFUND_PARCIAL),
                                    @ExampleObject(name = "total", summary = "Reembolso total",
                                            value = OrderExamples.REFUND_TOTAL)
                            }))
            @RequestBody(required = false) RefundOrderRequestDTO request) {
        RefundedOrder refunded = refundOrder.execute(id, OrderDtoMapper.toRefundRequest(request), idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(IDEMPOTENCY_HEADER, refunded.idempotencyKey())
                .body(OrderDtoMapper.toRefundResponse(refunded.refund()));
    }

    /**
     * Adiciona um pagamento a uma order em modo manual (POST /v1/orders/{order_id}/transactions do Mercado Pago).
     * Depois, processe a order em POST /api/v1/orders/{id}/process.
     */
    @Operation(summary = "Adicionar transação",
            description = "Adiciona o pagamento a uma order em modo manual (no máximo um). Depois, processe a order.")
    @PostMapping("/orders/{id}/transactions")
    public ResponseEntity<TransactionsResponseDTO> addTransactions(
            @Parameter(description = "Id da order (modo manual), devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id,
            @Parameter(description = "Chave de idempotência (1 a 128 caracteres). Se omitida, um UUID é gerado e devolvido no header da resposta.")
            @RequestHeader(value = IDEMPOTENCY_HEADER, required = false) String idempotencyKey,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AddTransactionsRequestDTO.class),
                            examples = {
                                    @ExampleObject(name = "pix", summary = "Pix",
                                            description = "A order precisa ter payer.email e external_reference.",
                                            value = OrderExamples.TRANSACTION_PIX),
                                    @ExampleObject(name = "cartao", summary = "Cartão de crédito (troque o token)",
                                            description = "O token deve ser gerado no frontend pelo CardForm/SDK JS "
                                                    + "do Mercado Pago com a Public Key. O valor do exemplo só passa "
                                                    + "na validação local.",
                                            value = OrderExamples.TRANSACTION_CARTAO),
                                    @ExampleObject(name = "boleto", summary = "Boleto",
                                            description = "A order precisa ter payer.email.",
                                            value = OrderExamples.TRANSACTION_BOLETO)
                            }))
            @RequestBody AddTransactionsRequestDTO request) {
        AddedTransactions added = addTransactions.execute(id, OrderDtoMapper.toNewTransactions(request), idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(IDEMPOTENCY_HEADER, added.idempotencyKey())
                .body(OrderDtoMapper.toTransactionsResponse(added.payments()));
    }

    /**
     * Atualiza o meio de pagamento de uma transação da order
     * (PUT /v1/orders/{order_id}/transactions/{transaction_id} do Mercado Pago). Envie só os campos que mudam.
     */
    @Operation(summary = "Atualizar transação",
            description = "Atualiza o meio de pagamento de uma transação (envie só os campos que mudam).")
    @PutMapping("/orders/{id}/transactions/{transactionId}")
    public ResponseEntity<TransactionUpdateResponseDTO> updateTransaction(
            @Parameter(description = "Id da order, devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id,
            @Parameter(description = "Id da transação (pagamento), devolvido na criação ou ao adicionar a transação",
                    example = "PAY01J67CQQH5904WDBVZEM4JMEP3")
            @PathVariable("transactionId") String transactionId,
            @Parameter(description = "Chave de idempotência (1 a 128 caracteres). Se omitida, um UUID é gerado e devolvido no header da resposta.")
            @RequestHeader(value = IDEMPOTENCY_HEADER, required = false) String idempotencyKey,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateTransactionRequestDTO.class),
                            examples = {
                                    @ExampleObject(name = "cartao", summary = "Trocar cartão e parcelas (troque o token)",
                                            description = "O token deve ser gerado no frontend pelo CardForm/SDK JS "
                                                    + "do Mercado Pago com a Public Key. O valor do exemplo só passa "
                                                    + "na validação local.",
                                            value = OrderExamples.UPDATE_TRANSACTION_CARTAO),
                                    @ExampleObject(name = "parcelas", summary = "Alterar só as parcelas",
                                            value = OrderExamples.UPDATE_TRANSACTION_PARCELAS)
                            }))
            @RequestBody UpdateTransactionRequestDTO request) {
        UpdatedTransaction updated = updateTransaction.execute(id, transactionId,
                OrderDtoMapper.toPaymentMethodUpdate(request), idempotencyKey);
        return ResponseEntity.ok()
                .header(IDEMPOTENCY_HEADER, updated.idempotencyKey())
                .body(OrderDtoMapper.toTransactionUpdateResponse(updated.paymentMethod()));
    }

    /**
     * Remove uma transação (pagamento) da order
     * (DELETE /v1/orders/{order_id}/transactions/{transaction_id} do Mercado Pago). Responde 204, sem corpo.
     */
    @Operation(summary = "Remover transação",
            description = "Remove a transação da order. Responde 204, sem corpo.")
    @DeleteMapping("/orders/{id}/transactions/{transactionId}")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Transação removida")
    public ResponseEntity<Void> deleteTransaction(
            @Parameter(description = "Id da order, devolvido na criação", example = "ORD01J49MMW3SSBK5PSV3DFR32959")
            @PathVariable("id") String id,
            @Parameter(description = "Id da transação (pagamento) a remover", example = "PAY01J67CQQH5904WDBVZEM4JMEP3")
            @PathVariable("transactionId") String transactionId) {
        deleteTransaction.execute(id, transactionId);
        return ResponseEntity.noContent().build();
    }
}
