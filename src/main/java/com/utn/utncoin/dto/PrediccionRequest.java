package com.utn.utncoin.dto;

import com.utn.utncoin.model.Pronostico;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PrediccionRequest {

    @NotNull(message = "Debe indicar el partido")
    private Long partidoId;

    @NotNull(message = "Debe elegir un pronostico (LOCAL, EMPATE o VISITANTE)")
    private Pronostico pronostico;

    @NotNull(message = "Debe indicar el monto a invertir")
    @Min(value = 1, message = "El monto debe ser mayor a 0")
    private Integer monto;

    public Long getPartidoId() { return partidoId; }
    public void setPartidoId(Long partidoId) { this.partidoId = partidoId; }

    public Pronostico getPronostico() { return pronostico; }
    public void setPronostico(Pronostico pronostico) { this.pronostico = pronostico; }

    public Integer getMonto() { return monto; }
    public void setMonto(Integer monto) { this.monto = monto; }
}
