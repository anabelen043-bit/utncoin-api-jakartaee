package com.utn.utncoin.security;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HU1: hash seguro de contrasenas.
 * Usa la libreria at.favre.lib:bcrypt; genera hashes $2a$ con costo 10,
 * compatibles con los que producia el BCryptPasswordEncoder de Spring.
 */
@ApplicationScoped
public class BCryptPasswordEncoder implements PasswordEncoder {

    private static final int COSTO = 10;

    @Override
    public String encode(String passwordPlano) {
        return BCrypt.withDefaults().hashToString(COSTO, passwordPlano.toCharArray());
    }

    @Override
    public boolean matches(String passwordPlano, String hash) {
        return BCrypt.verifyer().verify(passwordPlano.toCharArray(), hash).verified;
    }
}
