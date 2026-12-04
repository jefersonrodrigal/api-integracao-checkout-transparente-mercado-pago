package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import java.util.Map;

/**
 * Descrições dos códigos de erro do POST e do GET /v1/orders, conforme as referências (create-order, get-order, process-order, add-transaction-order, update-transaction-order, delete-transaction-order, cancel-order, capture-order, refund-order e search-order):
 * https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/create-order/post
 */
final class OrderErrorDescriptions {

    private static final Map<String, String> DESCRIPTIONS = Map.ofEntries(
            Map.entry("empty_required_header", "O header X-Idempotency-Key é obrigatório."),
            Map.entry("invalid_idempotency_key_length", "X-Idempotency-Key deve ter entre 1 e 128 caracteres."),
            Map.entry("required_properties", "Faltam propriedades obrigatórias. Veja os detalhes do erro."),
            Map.entry("unsupported_properties", "Foi enviada uma propriedade não suportada. Veja os detalhes do erro."),
            Map.entry("minimum_properties", "Não foi enviado o mínimo de propriedades necessárias."),
            Map.entry("property_type", "Propriedade com tipo errado (ex.: número no lugar de texto)."),
            Map.entry("minimum_items", "Uma lista tem menos itens que o mínimo."),
            Map.entry("maximum_items", "Uma lista tem mais itens que o permitido."),
            Map.entry("property_value", "Valor inválido em alguma propriedade (ex.: domínio de payer.email, config.location.state_id ou expiration_time)."),
            Map.entry("json_syntax_error", "JSON inválido."),
            Map.entry("invalid_properties", "Informações incorretas. Veja os detalhes do erro."),
            Map.entry("invalid_total_amount", "total_amount diferente da soma de transactions.payments[].amount."),
            Map.entry("order_invalid_sponsor_id", "integration_data.sponsor.id inválido."),
            Map.entry("invalid_header_value", "caller_id não encontrado."),
            Map.entry("order_builder_without_transactions", "Em modo manual, transactions deve ser null, não uma lista vazia."),
            Map.entry("invalid_order_type", "type inválido. Valor aceito: online."),
            Map.entry("required_search_params", "Busca sem begin_date e end_date, que são obrigatórios."),
            Map.entry("invalid_search_params", "Parâmetro de busca inválido: formato de data (RFC 3339), intervalo de datas (até 30 dias, begin_date não futura, end_date até 5 anos), paginação, ordenação ou filtro. Veja os detalhes do erro."),
            Map.entry("invalid_path_param", "O id da order informado no caminho não é válido."),
            Map.entry("order_not_found", "Order não encontrada. Confira o id devolvido na criação."),
            Map.entry("invalid_order_mode_for_operation", "Operação não permitida no processing_mode da order: só orders em modo manual podem ser processadas."),
            Map.entry("exceeded_number_of_transactions", "A order aceita no máximo uma transação. Remova as transações excedentes."),
            Map.entry("invalid_transaction_id", "O id da transação informado no caminho não é válido."),
            Map.entry("cannot_cancel_order", "O status da order não permite cancelamento: só orders com status created ou action_required podem ser canceladas."),
            Map.entry("order_already_canceled", "A order já foi cancelada."),
            Map.entry("cannot_capture_order", "O status da order não permite captura: só orders com status action_required e status_detail waiting_capture podem ser capturadas."),
            Map.entry("operation_not_supported", "Operação não suportada para esta order. Confira status e status_detail."),
            Map.entry("refund_amount_exceeds", "O valor do reembolso é maior que o valor disponível para reembolso."),
            Map.entry("transaction_not_found", "Transação não encontrada. Confira o id do pagamento."),
            Map.entry("order_already_refunded", "A order já foi reembolsada."),
            Map.entry("cannot_refund_order", "Não é possível reembolsar a order. Verifique se ela já foi reembolsada."),
            Map.entry("order_refund_already_in_process", "Já existe um reembolso total em andamento para esta order."),
            Map.entry("invalid_credentials", "Credenciais de teste não são aceitas: use usuários de teste com credenciais de produção no sandbox."),
            Map.entry("forbidden", "O Access Token não tem permissão para este recurso."),
            Map.entry("PA_UNAUTHORIZED_RESULT_FROM_POLICIES", "Conta bloqueada e chaves de API revogadas."),
            Map.entry("idempotency_key_already_used", "Este X-Idempotency-Key já foi usado. Envie um novo valor."),
            Map.entry("resource_locked", "X-Idempotency-Key bloqueado. Tente novamente em instantes."),
            Map.entry("too_many_requests", "Limite de requisições atingido. Respeite o header Retry-After."),
            Map.entry("usage_quota_exceeded", "Cota de uso atingida. Respeite o header Retry-After."),
            Map.entry("idempotency_validation_failed", "Falha na validação de idempotência. Tente novamente."),
            Map.entry("internal_error", "Erro interno do Mercado Pago. Tente novamente."));

    private OrderErrorDescriptions() {
    }

    static String describe(String errorCode) {
        return errorCode == null ? null : DESCRIPTIONS.get(errorCode);
    }
}
