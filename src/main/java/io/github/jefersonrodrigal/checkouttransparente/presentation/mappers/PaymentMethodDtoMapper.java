package io.github.jefersonrodrigal.checkouttransparente.presentation.mappers;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods.AvailablePaymentMethod;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.PaymentMethodResponseDTO;

import java.util.List;

/** Converte os meios de pagamento do domínio para o DTO HTTP. */
public final class PaymentMethodDtoMapper {

    private PaymentMethodDtoMapper() {
    }

    public static List<PaymentMethodResponseDTO> toResponse(List<AvailablePaymentMethod> methods) {
        return methods.stream().map(PaymentMethodDtoMapper::method).toList();
    }

    private static PaymentMethodResponseDTO method(AvailablePaymentMethod m) {
        return new PaymentMethodResponseDTO(
                m.id(), m.name(), m.paymentTypeId(), m.status(), m.secureThumbnail(), m.thumbnail(),
                m.deferredCapture(),
                m.settings().stream().map(PaymentMethodDtoMapper::settings).toList(),
                m.additionalInfoNeeded(),
                m.minAllowedAmount(), m.maxAllowedAmount(), m.accreditationTime(),
                m.financialInstitutions().stream()
                        .map(f -> new PaymentMethodResponseDTO.FinancialInstitution(f.id(), f.description()))
                        .toList(),
                m.processingModes());
    }

    private static PaymentMethodResponseDTO.Settings settings(AvailablePaymentMethod.Settings s) {
        var card = s.cardNumber();
        var code = s.securityCode();
        var bin = s.bin();
        return new PaymentMethodResponseDTO.Settings(
                card == null ? null : new PaymentMethodResponseDTO.CardNumber(card.length(), card.validation()),
                code == null ? null : new PaymentMethodResponseDTO.SecurityCode(code.mode(), code.length(), code.cardLocation()),
                bin == null ? null : new PaymentMethodResponseDTO.Bin(bin.pattern(), bin.exclusionPattern(), bin.installmentsPattern()));
    }
}
