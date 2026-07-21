package com.utn.utncoin.dto;

import com.utn.utncoin.model.Pronostico;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * HU10: cuerpo que envia el Servicio de Estadisticas via REST cuando
 * se registra el resultado oficial de un partido, para liquidar las predicciones.
 *
 * Las cuotas se envian junto con el resultado porque solo el servicio de
 * Estadisticas conoce la definicion/calculo de cuotas por partido.
 */
public class ResultadoPartidoNotificacion {

    @NotNull
    private Long partidoId;

    @NotNull
    private Pronostico resultadoOficial; // 1, X o 2 segun corresponda

    @NotNull
    private BigDecimal cuotaGanadora; // cuota aplicada a quienes acertaron

    public Long getPartidoId() { return partidoId; }
    public void setPartidoId(Long partidoId) { this.partidoId = partidoId; }

    public Pronostico getResultadoOficial() { return resultadoOficial; }
    public void setResultadoOficial(Pronostico resultadoOficial) { this.resultadoOficial = resultadoOficial; }

    public BigDecimal getCuotaGanadora() { return cuotaGanadora; }
    public void setCuotaGanadora(BigDecimal cuotaGanadora) { this.cuotaGanadora = cuotaGanadora; }
}
