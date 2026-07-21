package com.utn.utncoin.service;

import com.utn.utncoin.dto.ResultadoPartidoNotificacion;

public interface LiquidacionService {
    // HU10 + HU14: procesa la notificacion del servicio de Estadisticas
    // y liquida (premia o descarta) todas las predicciones de ese partido
    void liquidarPredicciones(ResultadoPartidoNotificacion notificacion);
}
