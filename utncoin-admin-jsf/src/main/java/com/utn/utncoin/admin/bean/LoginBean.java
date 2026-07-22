package com.utn.utncoin.admin.bean;

import java.io.Serializable;

import com.utn.utncoin.admin.dto.AuthResponseDto;
import com.utn.utncoin.admin.service.AuthClient;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@SessionScoped
public class LoginBean implements Serializable {

    @Inject
    transient AuthClient authClient;

    private String correo;
    private String password;
    private String token;
    private String nombre;
    private String rol;
    private boolean autenticado = false;

    public String login() {
        AuthResponseDto respuesta = authClient.login(correo, password);

        if (respuesta == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Credenciales invalidas", null));
            return null;
        }

        if (!"ADMINISTRADOR".equals(respuesta.getRol())) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Esta cuenta no tiene permisos de administrador", null));
            return null;
        }

        this.token = respuesta.getToken();
        this.nombre = respuesta.getNombre();
        this.rol = respuesta.getRol();
        this.autenticado = true;

        return "/usuarios.xhtml?faces-redirect=true";
    }

    public String logout() {
        this.token = null;
        this.autenticado = false;
        return "/login.xhtml?faces-redirect=true";
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getToken() { return token; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public boolean isAutenticado() { return autenticado; }
}