package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.CredencialesInvalidasException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CredencialesInvalidasMapper implements ExceptionMapper<CredencialesInvalidasException> {
    @Override
    public Response toResponse(CredencialesInvalidasException ex) {
        return Respuestas.json(Response.Status.UNAUTHORIZED, ex.getMessage());
    }
}
