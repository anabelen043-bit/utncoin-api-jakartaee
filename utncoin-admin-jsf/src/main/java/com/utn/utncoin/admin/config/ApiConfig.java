package com.utn.utncoin.admin.config;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ApiConfig {
    public String getUtncoinBaseUrl() {
        return System.getProperty("app.utncoin.base-url", "http://localhost:8081");
    }
}