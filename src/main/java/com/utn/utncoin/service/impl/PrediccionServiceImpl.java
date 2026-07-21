package com.utn.utncoin.service.impl;

import com.utn.utncoin.dto.PrediccionRequest;
import com.utn.utncoin.dto.PrediccionResponse;
import com.utn.utncoin.exception.PartidoCerradoException;
import com.utn.utncoin.exception.PrediccionDuplicadaException;
import com.utn.utncoin.exception.RecursoNoEncontradoException;
import com.utn.utncoin.exception.SaldoInsuficienteException;
import com.utn.utncoin.model.Prediccion;
import com.utn.utncoin.model.TipoTransaccion;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.PrediccionRepository;
import com.utn.utncoin.repository.UsuarioRepository;
import com.utn.utncoin.service.EstadisticasClient;
import com.utn.utncoin.service.PrediccionService;
import com.utn.utncoin.service.TransaccionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class PrediccionServiceImpl implements PrediccionService {

    @Inject
    PrediccionRepository prediccionRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    TransaccionService transaccionService;

    @Inject
    EstadisticasClient estadisticasClient;

    @Override
    @Transactional
    public PrediccionResponse crearPrediccion(Long usuarioId, PrediccionRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // HU13 - criterio: partido ya iniciado o finalizado
        if (!estadisticasClient.admitePredicciones(request.getPartidoId())) {
            throw new PartidoCerradoException();
        }

        // HU13 - criterio: monto supera el saldo disponible
        if (request.getMonto() > usuario.getSaldo()) {
            throw new SaldoInsuficienteException();
        }

        // HU13 - criterio: una sola prediccion por partido
        prediccionRepository.findByUsuarioIdAndPartidoId(usuarioId, request.getPartidoId())
                .ifPresent(p -> { throw new PrediccionDuplicadaException(); });

        Prediccion prediccion = new Prediccion(usuario, request.getPartidoId(),
                request.getPronostico(), request.getMonto());
        prediccion = prediccionRepository.save(prediccion);

        // Deduce el monto exacto del saldo y lo registra en el historial (HU13)
        transaccionService.registrarTransaccion(usuario, TipoTransaccion.APUESTA,
                -request.getMonto(), "Prediccion registrada para el partido " + request.getPartidoId());

        return new PrediccionResponse(prediccion);
    }

    @Override
    public List<PrediccionResponse> consultarPredicciones(Long usuarioId) {
        // HU16: el estado (PENDIENTE/GANADA/PERDIDA) ya vive en la entidad,
        // actualizado por el proceso de liquidacion (HU10/HU14)
        return prediccionRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId)
                .stream()
                .map(PrediccionResponse::new)
                .toList();
    }
}
