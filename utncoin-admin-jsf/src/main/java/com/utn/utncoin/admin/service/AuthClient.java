package com.utn.utncoin.admin.service;

import com.utn.utncoin.admin.config.ApiConfig;
import com.utn.utncoin.admin.dto.AuthResponseDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class AuthClient {

    @Inject
    ApiConfig config;

    public AuthResponseDto login(String correo, String password) {
        Client client = ClientBuilder.newClient();
        try {
            JsonObject body = Json.createObjectBuilder()
                    .add("correo", correo)
                    .add("password", password)
                    .build();

            Response response = client.target(config.getUtncoinBaseUrl())
                    .path("/api/auth/login")
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(body.toString()));

            if (response.getStatus() != 200) {
                return null;
            }
            return response.readEntity(AuthResponseDto.class);
        } finally {
            client.close();
        }
    }
}
