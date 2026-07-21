package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.CorreoYaRegistradoException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CorreoYaRegistradoMapper implements ExceptionMapper<CorreoYaRegistradoException> {
    @Override
    public Response toResponse(CorreoYaRegistradoException ex) {
        return Respuestas.json(Response.Status.CONFLICT, ex.getMessage());
    }
}
