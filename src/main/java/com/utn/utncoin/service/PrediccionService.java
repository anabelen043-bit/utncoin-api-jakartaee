package com.utn.utncoin.service;

import com.utn.utncoin.dto.PrediccionRequest;
import com.utn.utncoin.dto.PrediccionResponse;

import java.util.List;

public interface PrediccionService {

    // HU13
    PrediccionResponse crearPrediccion(Long usuarioId, PrediccionRequest request);

    // HU16
    List<PrediccionResponse> consultarPredicciones(Long usuarioId);
}
