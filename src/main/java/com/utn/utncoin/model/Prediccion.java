package com.utn.utncoin.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "predicciones",
    // HU13: "solo se permite una prediccion por partido" por usuario
    uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "partido_id"})
)
public class Prediccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // El partido vive en el servicio de Estadisticas; solo guardamos su id
    @Column(name = "partido_id", nullable = false)
    private Long partidoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Pronostico pronostico;

    @Column(nullable = false)
    private Integer monto;

    // Cuota aplicada al momento de liquidar (HU14)
    private BigDecimal cuota;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPrediccion estado = EstadoPrediccion.PENDIENTE;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public Prediccion() {}

    public Prediccion(Usuario usuario, Long partidoId, Pronostico pronostico, Integer monto) {
        this.usuario = usuario;
        this.partidoId = partidoId;
        this.pronostico = pronostico;
        this.monto = monto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Long getPartidoId() { return partidoId; }
    public void setPartidoId(Long partidoId) { this.partidoId = partidoId; }

    public Pronostico getPronostico() { return pronostico; }
    public void setPronostico(Pronostico pronostico) { this.pronostico = pronostico; }

    public Integer getMonto() { return monto; }
    public void setMonto(Integer monto) { this.monto = monto; }

    public BigDecimal getCuota() { return cuota; }
    public void setCuota(BigDecimal cuota) { this.cuota = cuota; }

    public EstadoPrediccion getEstado() { return estado; }
    public void setEstado(EstadoPrediccion estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
