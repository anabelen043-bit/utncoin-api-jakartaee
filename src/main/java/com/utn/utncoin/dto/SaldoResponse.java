package com.utn.utncoin.dto;

public class SaldoResponse {
    private Long usuarioId;
    private Integer saldo;

    public SaldoResponse(Long usuarioId, Integer saldo) {
        this.usuarioId = usuarioId;
        this.saldo = saldo;
    }

    public Long getUsuarioId() { return usuarioId; }
    public Integer getSaldo() { return saldo; }
}
