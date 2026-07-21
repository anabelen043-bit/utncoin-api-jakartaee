package com.utn.utncoin.security;

import com.utn.utncoin.config.AppConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Genera y valida los JWT usados para autenticar a los usuarios (HU2, HU3).
 * Mantiene ademas una lista de tokens invalidados en memoria para poder
 * "cerrar sesion" de forma efectiva con JWT (HU3).
 */
@ApplicationScoped
public class JwtService {

    @Inject
    AppConfig config;

    private SecretKey key;
    private long expirationMs;

    // Blacklist en memoria (thread-safe porque el servidor atiende requests en paralelo).
    // En produccion conviene usar Redis con expiracion automatica igual al TTL del token.
    private final Set<String> tokensInvalidados = ConcurrentHashMap.newKeySet();

    @PostConstruct
    void init() {
        this.key = Keys.hmacShaKeyFor(config.getJwtSecret().getBytes(StandardCharsets.UTF_8));
        this.expirationMs = config.getJwtExpirationMs();
    }

    public String generarToken(Long usuarioId, String correo, String rol) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expirationMs);
        return Jwts.builder()
                .subject(correo)
                .claim("usuarioId", usuarioId)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(key)
                .compact();
    }

    public Claims parsearClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean esValido(String token) {
        if (tokensInvalidados.contains(token)) {
            return false;
        }
        try {
            Claims claims = parsearClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    // HU3: invalida la sesion actual; un token invalidado no vuelve a ser aceptado
    public void invalidar(String token) {
        tokensInvalidados.add(token);
    }
}
