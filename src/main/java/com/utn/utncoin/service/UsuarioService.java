package com.utn.utncoin.service;

import com.utn.utncoin.dto.UsuarioResponse;
import com.utn.utncoin.model.Rol;

import java.util.List;

public interface UsuarioService {
    // HU17 - criterio 1
    List<UsuarioResponse> listar();

    // HU17 - criterios 2, 3 y 4
    UsuarioResponse cambiarRol(Long adminId, Long usuarioObjetivoId, Rol nuevoRol);
}
