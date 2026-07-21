package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.SaldoInsuficienteException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class SaldoInsuficienteMapper implements ExceptionMapper<SaldoInsuficienteException> {
    @Override
    public Response toResponse(SaldoInsuficienteException ex) {
        return Respuestas.json(Response.Status.BAD_REQUEST, ex.getMessage());
    }
}
