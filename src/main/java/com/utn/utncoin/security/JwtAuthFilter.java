package com.utn.utncoin.security;

import io.jsonwebtoken.Claims;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;

import java.security.Principal;

/**
 * Filtro JAX-RS equivalente al OncePerRequestFilter de Spring Security:
 * si llega un Bearer token valido, arma un SecurityContext con el usuario
 * y su rol; si no, deja pasar el request como anonimo (la autorizacion
 * por ruta la decide AuthorizationFilter).
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtAuthFilter implements ContainerRequestFilter {

    @Inject
    JwtService jwtService;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String header = requestContext.getHeaderString("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            if (jwtService.esValido(token)) {
                Claims claims = jwtService.parsearClaims(token);
                String rol = claims.get("rol", String.class);
                Long usuarioId = claims.get("usuarioId", Long.class);
                String correo = claims.getSubject();

                UsuarioPrincipal principal = new UsuarioPrincipal(usuarioId, correo, rol);
                boolean esSeguro = "https".equalsIgnoreCase(
                        requestContext.getUriInfo().getRequestUri().getScheme());

                requestContext.setSecurityContext(new SecurityContext() {
                    @Override
                    public Principal getUserPrincipal() { return principal; }

                    @Override
                    public boolean isUserInRole(String role) { return role.equals(principal.getRol()); }

                    @Override
                    public boolean isSecure() { return esSeguro; }

                    @Override
                    public String getAuthenticationScheme() { return "Bearer"; }
                });
            }
        }
    }
}
