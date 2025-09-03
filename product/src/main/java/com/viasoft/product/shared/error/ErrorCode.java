package com.viasoft.product.shared.error;

/** Códigos estáveis para o cliente tratar erros programaticamente. */
public enum ErrorCode {
    VALIDATION_ERROR("validation_error"),
    NOT_FOUND("not_found"),
    CONFLICT("conflict"),
    DUPLICATE("duplicate"),
    BAD_REQUEST("bad_request"),
    INTERNAL_ERROR("internal_error");

    private final String value;
    ErrorCode(String v) { this.value = v; }
    public String value() { return value; }
}
