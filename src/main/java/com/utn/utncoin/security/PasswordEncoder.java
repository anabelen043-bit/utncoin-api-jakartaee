package com.utn.utncoin.security;

/**
 * Contrato minimo equivalente al PasswordEncoder de Spring Security,
 * para no acoplar los servicios a la libreria concreta de BCrypt.
 */
public interface PasswordEncoder {
    String encode(String passwordPlano);
    boolean matches(String passwordPlano, String hash);
}
