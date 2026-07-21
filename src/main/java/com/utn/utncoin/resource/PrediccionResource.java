package com.utn.utncoin.resource;

import com.utn.utncoin.dto.PrediccionRequest;
import com.utn.utncoin.dto.PrediccionResponse;
import com.utn.utncoin.service.PrediccionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/usuarios/{usuarioId}/predicciones")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PrediccionResource {

    @Inject
    PrediccionService prediccionService;

    // HU13
    @POST
    public Response crear(@PathParam("usuarioId") Long usuarioId,
                          @Valid PrediccionRequest request) {
        PrediccionResponse respuesta = prediccionService.crearPrediccion(usuarioId, request);
        return Response.status(Response.Status.CREATED).entity(respuesta).build();
    }

    // HU16
    @GET
    public List<PrediccionResponse> listar(@PathParam("usuarioId") Long usuarioId) {
        return prediccionService.consultarPredicciones(usuarioId);
    }
}
