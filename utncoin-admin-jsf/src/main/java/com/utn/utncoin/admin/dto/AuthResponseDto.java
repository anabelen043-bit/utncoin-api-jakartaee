package com.utn.utncoin.admin.dto;

public class AuthResponseDto {
    private String token;
    private Long usuarioId;
    private String nombre;
    private String rol;
    private Integer saldo;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public Integer getSaldo() { return saldo; }
    public void setSaldo(Integer saldo) { this.saldo = saldo; }
}