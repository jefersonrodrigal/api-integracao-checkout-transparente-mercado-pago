package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Modo de processamento da order. */
public enum ProcessingMode implements CodedEnum {
    MANUAL("manual"),
    AUTOMATIC("automatic");

    private final String value;

    ProcessingMode(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    public static ProcessingMode fromValue(String raw) {
        return CodedEnum.parse(ProcessingMode.class, raw, "processing_mode");
    }
}
