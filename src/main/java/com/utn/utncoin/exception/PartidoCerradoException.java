package com.utn.utncoin.exception;

public class PartidoCerradoException extends RuntimeException {
    public PartidoCerradoException() {
        super("El tiempo para predecir este partido ha cerrado");
    }
}
