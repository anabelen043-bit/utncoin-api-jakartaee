package com.utn.utncoin.exception;

import java.util.Map;

/**
 * Errores de formato/negocio que no se pueden expresar con anotaciones
 * de Bean Validation, ej: "las contrasenas no coinciden".
 * HU1: "mostrara un mensaje de error especifico en el campo correspondiente".
 */
public class DatosInvalidosException extends RuntimeException {

    private final Map<String, String> errores;

    public DatosInvalidosException(Map<String, String> errores) {
        super("Datos invalidos");
        this.errores = errores;
    }

    public Map<String, String> getErrores() { return errores; }
}
