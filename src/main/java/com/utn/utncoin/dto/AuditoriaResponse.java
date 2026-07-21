package com.utn.utncoin.dto;

import com.utn.utncoin.model.AuditoriaLog;

import java.time.LocalDateTime;

public class AuditoriaResponse {
    private Long id;
    private String administrador;
    private String accion;
    private String detalle;
    private LocalDateTime fecha;

    public AuditoriaResponse(AuditoriaLog log) {
        this.id = log.getId();
        this.administrador = log.getAdministrador().getNombre();
        this.accion = log.getAccion();
        this.detalle = log.getDetalle();
        this.fecha = log.getFecha();
    }

    public Long getId() { return id; }
    public String getAdministrador() { return administrador; }
    public String getAccion() { return accion; }
    public String getDetalle() { return detalle; }
    public LocalDateTime getFecha() { return fecha; }
}
