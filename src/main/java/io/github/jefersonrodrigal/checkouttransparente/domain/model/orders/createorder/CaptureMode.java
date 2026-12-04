package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Modo de captura da order. */
public enum CaptureMode implements CodedEnum {
    MANUAL("manual"),
    AUTOMATIC("automatic"),
    AUTOMATIC_ASYNC("automatic_async");

    private final String value;

    CaptureMode(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    public static CaptureMode fromValue(String raw) {
        return CodedEnum.parse(CaptureMode.class, raw, "capture_mode");
    }
}
