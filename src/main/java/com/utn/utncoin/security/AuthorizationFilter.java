package com.utn.utncoin.security;

import com.utn.utncoin.exception.ApiErrorResponse;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * Replica las reglas por ruta del SecurityFilterChain de Spring:
 *   /api/auth/**        -> publico
 *   /api/liquidacion/** -> publico (HU10: llamada servidor-a-servidor de Estadisticas)
 *   /api/ranking/**     -> publico
 *   /api/usuarios/**    -> solo ADMINISTRADOR
 *   /api/auditoria/**   -> solo ADMINISTRADOR
 *   resto               -> requiere estar autenticado
 */
@Provider
@Priority(Priorities.AUTHORIZATION)
public class AuthorizationFilter implements ContainerRequestFilter {

    private static final String ROL_ADMIN = "ADMINISTRADOR";

    @Override
    public void filter(ContainerRequestContext requestContext) {
        // Ruta relativa al @ApplicationPath("/api"), ej: "auth/login", "usuarios/5/rol"
        String path = requestContext.getUriInfo().getPath();

        if (path.startsWith("auth") || path.startsWith("liquidacion") || path.startsWith("ranking")) {
            return; // publico
        }

        boolean autenticado = requestContext.getSecurityContext().getUserPrincipal() != null;

        if (path.startsWith("usuarios") || path.startsWith("auditoria")) {
            if (!autenticado) {
                abortar(requestContext, Response.Status.UNAUTHORIZED, "Debe iniciar sesion");
            } else if (!requestContext.getSecurityContext().isUserInRole(ROL_ADMIN)) {
                abortar(requestContext, Response.Status.FORBIDDEN, "Requiere rol de administrador");
            }
            return;
        }

        if (!autenticado) {
            abortar(requestContext, Response.Status.UNAUTHORIZED, "Debe iniciar sesion");
        }
    }

    private void abortar(ContainerRequestContext ctx, Response.Status status, String mensaje) {
        ctx.abortWith(Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiErrorResponse(status.getStatusCode(), mensaje))
                .build());
    }
}
