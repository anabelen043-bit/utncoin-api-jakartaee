package com.utn.utncoin.resource;

import com.utn.utncoin.dto.AuthResponse;
import com.utn.utncoin.dto.LoginRequest;
import com.utn.utncoin.dto.RegistroRequest;
import com.utn.utncoin.service.AuthService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// La ruta completa queda /api/auth gracias al @ApplicationPath("/api")
@Path("/auth")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    AuthService authService;

    // HU1
    @POST
    @Path("/registro")
    public Response registrar(@Valid RegistroRequest request) {
        AuthResponse respuesta = authService.registrar(request);
        return Response.status(Response.Status.CREATED).entity(respuesta).build();
    }

    // HU2
    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest request) {
        return Response.ok(authService.login(request)).build();
    }

    // HU3
    @POST
    @Path("/logout")
    public Response logout(@HeaderParam("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        authService.logout(token);
        return Response.noContent().build();
    }
}
