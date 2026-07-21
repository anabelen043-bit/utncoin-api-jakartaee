package com.utn.utncoin.service.impl;

import com.utn.utncoin.dto.SaldoResponse;
import com.utn.utncoin.dto.TransaccionResponse;
import com.utn.utncoin.exception.RecursoNoEncontradoException;
import com.utn.utncoin.model.TipoTransaccion;
import com.utn.utncoin.model.Transaccion;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.TransaccionRepository;
import com.utn.utncoin.repository.UsuarioRepository;
import com.utn.utncoin.service.TransaccionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class TransaccionServiceImpl implements TransaccionService {

    @Inject
    TransaccionRepository transaccionRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public void registrarTransaccion(Usuario usuario, TipoTransaccion tipo, Integer monto, String descripcion) {
        // monto puede ser negativo (ej: TipoTransaccion.APUESTA descuenta saldo)
        usuario.setSaldo(usuario.getSaldo() + monto);
        usuarioRepository.save(usuario);

        Transaccion transaccion = new Transaccion(usuario, tipo, monto, descripcion);
        transaccionRepository.save(transaccion);
    }

    @Override
    public SaldoResponse consultarSaldo(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        // HU11: saldo actual, siempre reflejado en tiempo real ya que se lee directo de la entidad
        return new SaldoResponse(usuario.getId(), usuario.getSaldo());
    }

    @Override
    public List<TransaccionResponse> consultarHistorial(Long usuarioId) {
        // HU12: si no hay transacciones, simplemente se devuelve una lista vacia;
        // el frontend/resource decide como comunicar "aun no ha realizado movimientos"
        return transaccionRepository.findByUsuarioIdOrderByFechaDesc(usuarioId)
                .stream()
                .map(TransaccionResponse::new)
                .toList();
    }
}
