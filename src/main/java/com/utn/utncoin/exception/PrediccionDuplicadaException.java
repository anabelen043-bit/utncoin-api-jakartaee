package com.utn.utncoin.exception;

public class PrediccionDuplicadaException extends RuntimeException {
    public PrediccionDuplicadaException() {
        super("Solo se permite una prediccion por partido");
    }
}
