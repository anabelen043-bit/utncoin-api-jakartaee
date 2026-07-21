package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.OperacionNoPermitidaException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class OperacionNoPermitidaMapper implements ExceptionMapper<OperacionNoPermitidaException> {
    @Override
    public Response toResponse(OperacionNoPermitidaException ex) {
        return Respuestas.json(Response.Status.FORBIDDEN, ex.getMessage());
    }
}
