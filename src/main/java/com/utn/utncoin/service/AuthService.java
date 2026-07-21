package com.utn.utncoin.service;

import com.utn.utncoin.dto.AuthResponse;
import com.utn.utncoin.dto.LoginRequest;
import com.utn.utncoin.dto.RegistroRequest;

public interface AuthService {

    // HU1
    AuthResponse registrar(RegistroRequest request);

    // HU2 (incluye bono diario)
    AuthResponse login(LoginRequest request);

    // HU3
    void logout(String token);
}
