package com.utn.utncoin.resource;

import com.utn.utncoin.dto.ResultadoPartidoNotificacion;
import com.utn.utncoin.service.LiquidacionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * HU10: endpoint que consume el Servicio de Estadisticas via su API REST
 * cuando se registra el resultado oficial de un partido (llamada servidor-a-servidor).
 *
 * IMPORTANTE: en produccion este endpoint no deberia quedar publico; agregar
 * un header de API key propio del servicio de Estadisticas y validarlo aca
 * (o moverlo detras de autenticacion mutua / red interna).
 */
@Path("/liquidacion")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LiquidacionResource {

    @Inject
    LiquidacionService liquidacionService;

    @POST
    @Path("/resultado")
    public Response recibirResultado(@Valid ResultadoPartidoNotificacion notificacion) {
        liquidacionService.liquidarPredicciones(notificacion);
        return Response.ok().build();
    }
}
