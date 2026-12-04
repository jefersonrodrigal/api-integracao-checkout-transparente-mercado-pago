package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods.AvailablePaymentMethod;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpPaymentMethodResponse;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Converte a resposta do GET /v1/payment_methods para o domínio. */
public final class MpPaymentMethodMapper {

    private MpPaymentMethodMapper() {
    }

    public static List<AvailablePaymentMethod> toDomain(MpPaymentMethodResponse[] response) {
        return Arrays.stream(response).filter(Objects::nonNull).map(MpPaymentMethodMapper::method).toList();
    }

    private static AvailablePaymentMethod method(MpPaymentMethodResponse m) {
        return new AvailablePaymentMethod(
                m.id(), m.name(), m.paymentTypeId(), m.status(), m.secureThumbnail(), m.thumbnail(),
                m.deferredCapture(),
                m.settings() == null ? null : m.settings().stream()
                        .filter(Objects::nonNull).map(MpPaymentMethodMapper::settings).toList(),
                m.additionalInfoNeeded(),
                m.minAllowedAmount(), m.maxAllowedAmount(), m.accreditationTime(),
                m.financialInstitutions() == null ? null : m.financialInstitutions().stream()
                        .filter(Objects::nonNull)
                        .map(f -> new AvailablePaymentMethod.FinancialInstitution(f.id(), f.description()))
                        .toList(),
                m.processingModes());
    }

    private static AvailablePaymentMethod.Settings settings(MpPaymentMethodResponse.Settings s) {
        var card = s.cardNumber();
        var code = s.securityCode();
        var bin = s.bin();
        return new AvailablePaymentMethod.Settings(
                card == null ? null : new AvailablePaymentMethod.CardNumber(card.length(), card.validation()),
                code == null ? null : new AvailablePaymentMethod.SecurityCode(code.mode(), code.length(), code.cardLocation()),
                bin == null ? null : new AvailablePaymentMethod.Bin(bin.pattern(), bin.exclusionPattern(), bin.installmentsPattern()));
    }
}
