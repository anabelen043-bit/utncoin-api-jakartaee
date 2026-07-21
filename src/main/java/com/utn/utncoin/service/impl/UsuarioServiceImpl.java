package com.utn.utncoin.service.impl;

import com.utn.utncoin.dto.UsuarioResponse;
import com.utn.utncoin.exception.OperacionNoPermitidaException;
import com.utn.utncoin.exception.RecursoNoEncontradoException;
import com.utn.utncoin.model.Rol;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.UsuarioRepository;
import com.utn.utncoin.service.AuditoriaService;
import com.utn.utncoin.service.UsuarioService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    AuditoriaService auditoriaService;

    @Override
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::new).toList();
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarRol(Long adminId, Long usuarioObjetivoId, Rol nuevoRol) {
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Administrador no encontrado"));

        // HU17 - criterio: el administrador no puede modificar su propio rol
        if (adminId.equals(usuarioObjetivoId)) {
            throw new OperacionNoPermitidaException("No puede modificar su propio rol");
        }

        Usuario objetivo = usuarioRepository.findById(usuarioObjetivoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // HU17 - criterio: no puede modificar el rol de otro administrador
        if (objetivo.getRol() == Rol.ADMINISTRADOR) {
            throw new OperacionNoPermitidaException("No puede modificar el rol de otro administrador");
        }

        Rol rolAnterior = objetivo.getRol();
        objetivo.setRol(nuevoRol);
        objetivo = usuarioRepository.save(objetivo); // HU17: permisos actualizados de forma inmediata

        // HU18: auditoria de la accion administrativa
        auditoriaService.registrarAccion(admin, "CAMBIO_ROL",
                "Usuario " + objetivo.getId() + " paso de " + rolAnterior + " a " + nuevoRol);

        return new UsuarioResponse(objetivo);
    }
}
