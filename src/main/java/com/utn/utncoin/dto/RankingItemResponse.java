package com.utn.utncoin.dto;

public class RankingItemResponse {
    private String nombre;
    private Integer saldo;
    private long prediccionesAcertadas;

    public RankingItemResponse(String nombre, Integer saldo, long prediccionesAcertadas) {
        this.nombre = nombre;
        this.saldo = saldo;
        this.prediccionesAcertadas = prediccionesAcertadas;
    }

    public String getNombre() { return nombre; }
    public Integer getSaldo() { return saldo; }
    public long getPrediccionesAcertadas() { return prediccionesAcertadas; }
}
