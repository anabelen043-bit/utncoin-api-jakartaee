package com.utn.utncoin;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activa JAX-RS y define el prefijo de todos los endpoints.
 * Equivale al server.servlet.context-path + @RequestMapping("/api/...") de Spring.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
