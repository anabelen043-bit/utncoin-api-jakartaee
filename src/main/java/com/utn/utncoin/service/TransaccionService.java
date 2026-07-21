package com.utn.utncoin.service;

import com.utn.utncoin.dto.SaldoResponse;
import com.utn.utncoin.dto.TransaccionResponse;
import com.utn.utncoin.model.TipoTransaccion;
import com.utn.utncoin.model.Usuario;

import java.util.List;

public interface TransaccionService {

    // Registra el movimiento y ajusta el saldo del usuario (HU12)
    void registrarTransaccion(Usuario usuario, TipoTransaccion tipo, Integer monto, String descripcion);

    // HU11
    SaldoResponse consultarSaldo(Long usuarioId);

    // HU12
    List<TransaccionResponse> consultarHistorial(Long usuarioId);
}
