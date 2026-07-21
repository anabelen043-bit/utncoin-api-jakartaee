package com.utn.utncoin.dto;

public class AuthResponse {
    private String token;
    private Long usuarioId;
    private String nombre;
    private String rol;
    private Integer saldo;

    public AuthResponse(String token, Long usuarioId, String nombre, String rol, Integer saldo) {
        this.token = token;
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.rol = rol;
        this.saldo = saldo;
    }

    public String getToken() { return token; }
    public Long getUsuarioId() { return usuarioId; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public Integer getSaldo() { return saldo; }
}
