package com.utn.utncoin.service;

/**
 * Puerto hacia el microservicio de Estadisticas (duenio de los datos de partidos).
 * HU13: antes de crear una prediccion hay que saber si el partido ya inicio o finalizo.
 * Se define como interfaz para poder mockearla facilmente en los tests.
 */
public interface EstadisticasClient {
    boolean admitePredicciones(Long partidoId);
}
