package com.utn.utncoin.exception;

public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {
        super("Contrasena o correo incorrectos");
    }
}
