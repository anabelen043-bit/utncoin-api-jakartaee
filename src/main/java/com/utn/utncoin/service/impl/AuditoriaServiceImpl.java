package com.utn.utncoin.service.impl;

import com.utn.utncoin.dto.AuditoriaResponse;
import com.utn.utncoin.model.AuditoriaLog;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.AuditoriaLogRepository;
import com.utn.utncoin.service.AuditoriaService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class AuditoriaServiceImpl implements AuditoriaService {

    @Inject
    AuditoriaLogRepository auditoriaLogRepository;

    @Override
    public void registrarAccion(Usuario administrador, String accion, String detalle) {
        auditoriaLogRepository.save(new AuditoriaLog(administrador, accion, detalle));
    }

    @Override
    public List<AuditoriaResponse> listar() {
        return auditoriaLogRepository.findAllByOrderByFechaDesc()
                .stream()
                .map(AuditoriaResponse::new)
                .toList();
    }
}
