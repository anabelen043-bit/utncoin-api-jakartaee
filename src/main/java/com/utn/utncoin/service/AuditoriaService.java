package com.utn.utncoin.service;

import com.utn.utncoin.dto.AuditoriaResponse;
import com.utn.utncoin.model.Usuario;

import java.util.List;

public interface AuditoriaService {
    // HU18 - criterio 1: registra la accion administrativa
    void registrarAccion(Usuario administrador, String accion, String detalle);

    // HU18 - criterio 2: listado ordenado cronologicamente descendente
    List<AuditoriaResponse> listar();
}
