package com.utn.utncoin.service.impl;

import com.utn.utncoin.config.AppConfig;
import com.utn.utncoin.service.EstadisticasClient;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;

/**
 * Llama al microservicio de Estadisticas para saber el estado de un partido.
 * Se asume un endpoint GET {baseUrl}/api/partidos/{id}/estado que responde
 * { "estado": "PROGRAMADO" | "EN_CURSO" | "FINALIZADO" }.
 * Reemplaza al RestTemplate de Spring por el cliente estandar de Jakarta REST.
 */
@ApplicationScoped
public class EstadisticasClientImpl implements EstadisticasClient {

    @Inject
    AppConfig config;

    private Client client;

    @PostConstruct
    void init() {
        this.client = ClientBuilder.newClient();
    }

    @PreDestroy
    void destroy() {
        if (client != null) {
            client.close();
        }
    }

    @Override
    public boolean admitePredicciones(Long partidoId) {
        Map<?, ?> respuesta = client.target(config.getEstadisticasBaseUrl())
                .path("/api/partidos/{id}/estado")
                .resolveTemplate("id", partidoId)
                .request(MediaType.APPLICATION_JSON)
                .get(Map.class);

        if (respuesta == null) return false;
        String estado = String.valueOf(respuesta.get("estado"));
        return "PROGRAMADO".equals(estado);
    }
}
