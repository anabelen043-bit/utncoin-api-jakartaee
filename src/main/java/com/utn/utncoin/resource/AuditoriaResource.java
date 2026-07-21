package com.utn.utncoin.resource;

import com.utn.utncoin.dto.AuditoriaResponse;
import com.utn.utncoin.service.AuditoriaService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

// HU18: protegido en AuthorizationFilter (solo rol ADMINISTRADOR)
@Path("/auditoria")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class AuditoriaResource {

    @Inject
    AuditoriaService auditoriaService;

    @GET
    public List<AuditoriaResponse> listar() {
        return auditoriaService.listar();
    }
}
