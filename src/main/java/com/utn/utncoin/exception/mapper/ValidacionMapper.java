package com.utn.utncoin.exception.mapper;

import com.utn.utncoin.exception.ApiErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Equivalente al handler de MethodArgumentNotValidException en Spring:
 * arma un mapa campo -> mensaje con las violaciones de Bean Validation.
 */
@Provider
public class ValidacionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException ex) {
        Map<String, String> errores = new HashMap<>();
        for (ConstraintViolation<?> violacion : ex.getConstraintViolations()) {
            errores.put(nombreDelCampo(violacion), violacion.getMessage());
        }
        ApiErrorResponse body = new ApiErrorResponse(
                Response.Status.BAD_REQUEST.getStatusCode(), "Datos invalidos", errores);
        return Respuestas.json(Response.Status.BAD_REQUEST, body);
    }

    /**
     * El path de la violacion llega como "registrar.arg0.correo";
     * nos quedamos solo con el ultimo nodo ("correo") para replicar
     * el formato de errores por campo de la version Spring.
     */
    private String nombreDelCampo(ConstraintViolation<?> violacion) {
        String nombre = "";
        Iterator<Path.Node> it = violacion.getPropertyPath().iterator();
        while (it.hasNext()) {
            nombre = it.next().getName();
        }
        return nombre;
    }
}
