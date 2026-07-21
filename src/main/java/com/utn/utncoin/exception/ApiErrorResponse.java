package com.utn.utncoin.exception;

import java.time.LocalDateTime;
import java.util.Map;

public class ApiErrorResponse {
    private LocalDateTime timestamp = LocalDateTime.now();
    private int status;
    private String mensaje;
    private Map<String, String> errores; // errores de validacion por campo

    public ApiErrorResponse(int status, String mensaje) {
        this.status = status;
        this.mensaje = mensaje;
    }

    public ApiErrorResponse(int status, String mensaje, Map<String, String> errores) {
        this(status, mensaje);
        this.errores = errores;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getMensaje() { return mensaje; }
    public Map<String, String> getErrores() { return errores; }
}
