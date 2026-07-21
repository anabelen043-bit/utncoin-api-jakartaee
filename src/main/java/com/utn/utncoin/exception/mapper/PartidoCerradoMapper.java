package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.PartidoCerradoException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class PartidoCerradoMapper implements ExceptionMapper<PartidoCerradoException> {
    @Override
    public Response toResponse(PartidoCerradoException ex) {
        return Respuestas.json(Response.Status.BAD_REQUEST, ex.getMessage());
    }
}
