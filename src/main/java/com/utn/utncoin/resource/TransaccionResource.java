package com.utn.utncoin.resource;

import com.utn.utncoin.dto.SaldoResponse;
import com.utn.utncoin.dto.TransaccionResponse;
import com.utn.utncoin.service.TransaccionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/usuarios/{usuarioId}")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class TransaccionResource {

    @Inject
    TransaccionService transaccionService;

    // HU11
    @GET
    @Path("/saldo")
    public SaldoResponse consultarSaldo(@PathParam("usuarioId") Long usuarioId) {
        return transaccionService.consultarSaldo(usuarioId);
    }

    // HU12
    @GET
    @Path("/transacciones")
    public List<TransaccionResponse> consultarHistorial(@PathParam("usuarioId") Long usuarioId) {
        return transaccionService.consultarHistorial(usuarioId);
    }
}
