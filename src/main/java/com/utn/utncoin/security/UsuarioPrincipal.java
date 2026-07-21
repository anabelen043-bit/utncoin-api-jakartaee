package com.utn.utncoin.security;

import java.security.Principal;

/**
 * Principal que viaja en el SecurityContext de JAX-RS con los datos del JWT.
 * Reemplaza al UsernamePasswordAuthenticationToken de Spring Security.
 */
public class UsuarioPrincipal implements Principal {

    private final Long usuarioId;
    private final String correo;
    private final String rol;

    public UsuarioPrincipal(Long usuarioId, String correo, String rol) {
        this.usuarioId = usuarioId;
        this.correo = correo;
        this.rol = rol;
    }

    @Override
    public String getName() {
        return correo;
    }

    public Long getUsuarioId() { return usuarioId; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
}
