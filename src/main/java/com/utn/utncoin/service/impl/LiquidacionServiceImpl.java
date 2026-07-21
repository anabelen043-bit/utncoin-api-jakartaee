package com.utn.utncoin.service.impl;

import com.utn.utncoin.dto.ResultadoPartidoNotificacion;
import com.utn.utncoin.model.EstadoPrediccion;
import com.utn.utncoin.model.Prediccion;
import com.utn.utncoin.model.TipoTransaccion;
import com.utn.utncoin.repository.PrediccionRepository;
import com.utn.utncoin.service.LiquidacionService;
import com.utn.utncoin.service.TransaccionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
public class LiquidacionServiceImpl implements LiquidacionService {

    @Inject
    PrediccionRepository prediccionRepository;

    @Inject
    TransaccionService transaccionService;

    @Override
    @Transactional
    public void liquidarPredicciones(ResultadoPartidoNotificacion notificacion) {
        // HU10: esta operacion la dispara la notificacion REST del Servicio de Estadisticas
        // cuando se registra el resultado oficial de un partido (HU9).

        // Todas las predicciones pendientes de ese partido (ganadoras y perdedoras)
        var pendientes = prediccionRepository.findByPartidoIdAndEstado(
                notificacion.getPartidoId(), EstadoPrediccion.PENDIENTE);

        for (Prediccion prediccion : pendientes) {
            boolean acerto = prediccion.getPronostico() == notificacion.getResultadoOficial();

            if (acerto) {
                // HU14: acredita monto apostado * cuota correspondiente
                prediccion.setEstado(EstadoPrediccion.GANADA);
                prediccion.setCuota(notificacion.getCuotaGanadora());

                int premio = BigDecimal.valueOf(prediccion.getMonto())
                        .multiply(notificacion.getCuotaGanadora())
                        .setScale(0, RoundingMode.HALF_UP)
                        .intValue();

                transaccionService.registrarTransaccion(prediccion.getUsuario(), TipoTransaccion.PREMIO,
                        premio, "Premio por prediccion acertada del partido " + prediccion.getPartidoId());
            } else {
                // HU14: predicciones incorrectas no reciben recompensa
                prediccion.setEstado(EstadoPrediccion.PERDIDA);
            }

            prediccionRepository.save(prediccion);
        }
    }
}
