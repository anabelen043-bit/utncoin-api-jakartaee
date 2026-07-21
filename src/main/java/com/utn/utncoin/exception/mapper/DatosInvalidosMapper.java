package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.ApiErrorResponse;
import com.utn.utncoin.exception.DatosInvalidosException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DatosInvalidosMapper implements ExceptionMapper<DatosInvalidosException> {
    @Override
    public Response toResponse(DatosInvalidosException ex) {
        ApiErrorResponse body = new ApiErrorResponse(
                Response.Status.BAD_REQUEST.getStatusCode(), "Datos invalidos", ex.getErrores());
        return Respuestas.json(Response.Status.BAD_REQUEST, body);
    }
}
