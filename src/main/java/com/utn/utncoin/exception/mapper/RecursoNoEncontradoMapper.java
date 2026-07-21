package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.RecursoNoEncontradoException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class RecursoNoEncontradoMapper implements ExceptionMapper<RecursoNoEncontradoException> {
    @Override
    public Response toResponse(RecursoNoEncontradoException ex) {
        return Respuestas.json(Response.Status.NOT_FOUND, ex.getMessage());
    }
}
