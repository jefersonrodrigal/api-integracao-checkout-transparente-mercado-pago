package io.github.jefersonrodrigal.checkouttransparente.presentation.controllers.paymentmethods;

import io.github.jefersonrodrigal.checkouttransparente.presentation.docs.ApiTags;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.paymentmethods.ListPaymentMethodsUseCase;
import io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.PaymentMethodDtoMapper;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.PaymentMethodResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = ApiTags.PAYMENT_METHODS)
@RestController
@RequestMapping("/api/v1")
public class PaymentMethodController {

    private final ListPaymentMethodsUseCase listPaymentMethods;

    public PaymentMethodController(ListPaymentMethodsUseCase listPaymentMethods) {
        this.listPaymentMethods = listPaymentMethods;
    }

    /**
     * Lista os meios de pagamento disponíveis para a conta do MP_ACCESS_TOKEN
     * (GET /v1/payment_methods do Mercado Pago), com tipo, limites de valor e regras do cartão.
     */
    @Operation(summary = "Listar meios de pagamento",
            description = "Meios de pagamento disponíveis para a conta do MP_ACCESS_TOKEN, com tipo, limites de valor, prazo de crédito e regras do cartão.")
    @GetMapping("/payment-methods")
    public ResponseEntity<List<PaymentMethodResponseDTO>> listPaymentMethods() {
        return ResponseEntity.ok(PaymentMethodDtoMapper.toResponse(listPaymentMethods.execute()));
    }
}
