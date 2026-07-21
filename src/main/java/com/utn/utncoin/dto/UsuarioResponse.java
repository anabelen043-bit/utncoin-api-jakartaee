package com.utn.utncoin.dto;

import com.utn.utncoin.model.Usuario;

public class UsuarioResponse {
    private Long id;
    private String nombre;
    private String correo;
    private String rol;
    private Integer saldo;

    public UsuarioResponse(Usuario u) {
        this.id = u.getId();
        this.nombre = u.getNombre();
        this.correo = u.getCorreo();
        this.rol = u.getRol().name();
        this.saldo = u.getSaldo();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public Integer getSaldo() { return saldo; }
}
