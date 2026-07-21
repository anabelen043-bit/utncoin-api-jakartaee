package com.utn.utncoin.dto;

import com.utn.utncoin.model.Transaccion;

import java.time.LocalDateTime;

public class TransaccionResponse {
    private Long id;
    private String tipo;
    private Integer monto;
    private LocalDateTime fecha;
    private String descripcion;

    public TransaccionResponse(Transaccion t) {
        this.id = t.getId();
        this.tipo = t.getTipo().name();
        this.monto = t.getMonto();
        this.fecha = t.getFecha();
        this.descripcion = t.getDescripcion();
    }

    public Long getId() { return id; }
    public String getTipo() { return tipo; }
    public Integer getMonto() { return monto; }
    public LocalDateTime getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
}
