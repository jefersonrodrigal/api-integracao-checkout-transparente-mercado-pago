package io.github.jefersonrodrigal.checkouttransparente.presentation.handlers;

import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.DomainException;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.ErrorResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Regra de negócio violada (campo obrigatório, grant_type inválido...). */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponseDTO> handleDomain(DomainException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponseDTO(ex.getMessage(), "invalid_request", 400, null));
    }

    /** JSON malformado ou com tipo errado (ex.: texto onde se espera número). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponseDTO("Corpo da requisição ausente ou JSON inválido.", "json_syntax_error", 400, null));
    }

    /** Parâmetro de URL com tipo errado (ex.: page=abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponseDTO("Parâmetro " + ex.getName() + " com valor inválido: '" + ex.getValue() + "'",
                        "invalid_request", 400, null));
    }

    /** Recusa ou falha do Mercado Pago, repassada com o status original. */
    @ExceptionHandler(PaymentProviderException.class)
    public ResponseEntity<ErrorResponseDTO> handleProvider(PaymentProviderException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(new ErrorResponseDTO(ex.getMessage(), ex.getCode(), ex.getStatus(), ex.getDetails()));
    }
}
