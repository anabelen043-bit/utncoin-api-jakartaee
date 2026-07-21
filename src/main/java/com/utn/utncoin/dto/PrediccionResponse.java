package com.utn.utncoin.dto;

import com.utn.utncoin.model.Prediccion;

import java.time.LocalDateTime;

public class PrediccionResponse {
    private Long id;
    private Long partidoId;
    private String pronostico;
    private Integer monto;
    private String estado;
    private LocalDateTime fechaCreacion;

    public PrediccionResponse(Prediccion p) {
        this.id = p.getId();
        this.partidoId = p.getPartidoId();
        this.pronostico = p.getPronostico().name();
        this.monto = p.getMonto();
        this.estado = p.getEstado().name();
        this.fechaCreacion = p.getFechaCreacion();
    }

    public Long getId() { return id; }
    public Long getPartidoId() { return partidoId; }
    public String getPronostico() { return pronostico; }
    public Integer getMonto() { return monto; }
    public String getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
