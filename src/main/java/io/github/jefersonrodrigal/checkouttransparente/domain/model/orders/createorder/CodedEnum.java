package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Enum com o código textual usado pela API (ex.: "credit_card"). */
public interface CodedEnum {

    String value();

    /** Converte o código no enum; vazio vira null; desconhecido vira InvalidOrderException. */
    static <E extends Enum<E> & CodedEnum> E parse(Class<E> type, String raw, String field) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        for (E constant : type.getEnumConstants()) {
            if (constant.value().equals(raw)) {
                return constant;
            }
        }
        throw new InvalidOrderException(field + " inválido: '" + raw + "'. Valores aceitos: "
                + Arrays.stream(type.getEnumConstants()).map(CodedEnum::value).collect(Collectors.joining(", ")));
    }
}
