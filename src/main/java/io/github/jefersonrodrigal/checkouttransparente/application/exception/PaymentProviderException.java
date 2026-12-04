package io.github.jefersonrodrigal.checkouttransparente.application.exception;

/**
 * Erro vindo do provedor de pagamento (recusa ou falha de comunicação),
 * já traduzido para um formato independente do provedor.
 */
public class PaymentProviderException extends RuntimeException {

    private final int status;
    private final String code;
    private final Object details;

    public PaymentProviderException(int status, String code, String message, Object details, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.code = code;
        this.details = details;
    }

    /** Status HTTP sugerido para repassar ao cliente. */
    public int getStatus() {
        return status;
    }

    /** Código do erro (ex.: invalid_client). */
    public String getCode() {
        return code;
    }

    public Object getDetails() {
        return details;
    }
}
