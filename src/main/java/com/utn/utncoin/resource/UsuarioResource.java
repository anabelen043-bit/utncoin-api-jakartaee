package com.utn.utncoin.resource;

import com.utn.utncoin.dto.CambioRolRequest;
import com.utn.utncoin.dto.UsuarioResponse;
import com.utn.utncoin.security.UsuarioPrincipal;
import com.utn.utncoin.service.UsuarioService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.util.List;

// HU17: protegido en AuthorizationFilter (solo rol ADMINISTRADOR)
@Path("/usuarios")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    UsuarioService usuarioService;

    @GET
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PUT
    @Path("/{usuarioId}/rol")
    public UsuarioResponse cambiarRol(@Context SecurityContext securityContext,
                                      @PathParam("usuarioId") Long usuarioId,
                                      @Valid CambioRolRequest request) {
        // El principal lo armo JwtAuthFilter a partir de los claims del JWT
        UsuarioPrincipal principal = (UsuarioPrincipal) securityContext.getUserPrincipal();
        Long adminId = principal.getUsuarioId();
        return usuarioService.cambiarRol(adminId, usuarioId, request.getNuevoRol());
    }
}
