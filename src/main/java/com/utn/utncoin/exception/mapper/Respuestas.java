package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.ApiErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Helper compartido por los ExceptionMapper. En conjunto reemplazan
 * al @RestControllerAdvice (GlobalExceptionHandler) de la version Spring.
 */
final class Respuestas {

    private Respuestas() {}

    static Response json(Response.Status status, ApiErrorResponse body) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }

    static Response json(Response.Status status, String mensaje) {
        return json(status, new ApiErrorResponse(status.getStatusCode(), mensaje));
    }
}
