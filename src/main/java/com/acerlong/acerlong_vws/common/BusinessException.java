package com.acerlong.acerlong_vws.common;

/** Error de regla de negocio: se muestra al usuario como mensaje. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
