package com.utn.utncoin.exception;

public class CorreoYaRegistradoException extends RuntimeException {
    public CorreoYaRegistradoException(String correo) {
        super("El correo ya esta en uso: " + correo);
    }
}
