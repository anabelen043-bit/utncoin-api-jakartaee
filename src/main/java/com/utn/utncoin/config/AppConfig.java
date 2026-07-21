package com.utn.utncoin.config;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reemplaza a los @Value("${...}") de Spring: carga application.properties
 * desde el classpath y permite sobreescribir cualquier valor con
 * propiedades de sistema (-Dapp.jwt.secret=... al arrancar WildFly).
 */
@ApplicationScoped
public class AppConfig {

    private final Properties props = new Properties();

    @PostConstruct
    void init() {
        try (InputStream in = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer application.properties", e);
        }
    }

    private String get(String clave, String porDefecto) {
        return System.getProperty(clave, props.getProperty(clave, porDefecto));
    }

    public String getJwtSecret() {
        return get("app.jwt.secret", "cambia-este-secreto-por-uno-largo-y-seguro-de-al-menos-32-bytes");
    }

    public long getJwtExpirationMs() {
        return Long.parseLong(get("app.jwt.expiration-ms", "3600000"));
    }

    public int getSaldoInicial() {
        return Integer.parseInt(get("app.coins.saldo-inicial", "10"));
    }

    public int getBonoDiario() {
        return Integer.parseInt(get("app.coins.bono-diario", "1"));
    }

    public String getEstadisticasBaseUrl() {
        return get("app.estadisticas.base-url", "http://localhost:8080");
    }
}
