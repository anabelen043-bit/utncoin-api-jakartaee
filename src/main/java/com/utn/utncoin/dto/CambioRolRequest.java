package com.utn.utncoin.dto;

import com.utn.utncoin.model.Rol;
import jakarta.validation.constraints.NotNull;

public class CambioRolRequest {

    @NotNull(message = "Debe indicar el nuevo rol")
    private Rol nuevoRol;

    public Rol getNuevoRol() { return nuevoRol; }
    public void setNuevoRol(Rol nuevoRol) { this.nuevoRol = nuevoRol; }
}
