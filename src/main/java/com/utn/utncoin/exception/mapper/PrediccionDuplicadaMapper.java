package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.PrediccionDuplicadaException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class PrediccionDuplicadaMapper implements ExceptionMapper<PrediccionDuplicadaException> {
    @Override
    public Response toResponse(PrediccionDuplicadaException ex) {
        return Respuestas.json(Response.Status.CONFLICT, ex.getMessage());
    }
}
