package com.utn.utncoin.service;

import com.utn.utncoin.dto.PrediccionRequest;
import com.utn.utncoin.dto.PrediccionResponse;
import com.utn.utncoin.exception.PartidoCerradoException;
import com.utn.utncoin.exception.PrediccionDuplicadaException;
import com.utn.utncoin.exception.SaldoInsuficienteException;
import com.utn.utncoin.model.Pronostico;
import com.utn.utncoin.model.Prediccion;
import com.utn.utncoin.model.TipoTransaccion;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.PrediccionRepository;
import com.utn.utncoin.repository.UsuarioRepository;
import com.utn.utncoin.service.impl.PrediccionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrediccionServiceImplTest {

    @Mock private PrediccionRepository prediccionRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private TransaccionService transaccionService;
    @Mock private EstadisticasClient estadisticasClient;

    @InjectMocks
    private PrediccionServiceImpl prediccionService;

    private Usuario crearUsuarioConSaldo(int saldo) {
        Usuario usuario = new Usuario("Juan", "juan@utn.edu.ar", "hash");
        usuario.setId(1L);
        usuario.setSaldo(saldo);
        return usuario;
    }

    @Test
    void crearPrediccion_conPartidoCerrado_lanzaExcepcion() {
        Usuario usuario = crearUsuarioConSaldo(100);
        PrediccionRequest request = new PrediccionRequest();
        request.setPartidoId(5L);
        request.setPronostico(Pronostico.LOCAL);
        request.setMonto(10);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(estadisticasClient.admitePredicciones(5L)).thenReturn(false);

        assertThrows(PartidoCerradoException.class, () -> prediccionService.crearPrediccion(1L, request));
    }

    @Test
    void crearPrediccion_conMontoMayorAlSaldo_lanzaSaldoInsuficiente() {
        Usuario usuario = crearUsuarioConSaldo(5);
        PrediccionRequest request = new PrediccionRequest();
        request.setPartidoId(5L);
        request.setPronostico(Pronostico.LOCAL);
        request.setMonto(10);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(estadisticasClient.admitePredicciones(5L)).thenReturn(true);

        assertThrows(SaldoInsuficienteException.class, () -> prediccionService.crearPrediccion(1L, request));
    }

    @Test
    void crearPrediccion_siYaExisteParaElPartido_lanzaPrediccionDuplicada() {
        Usuario usuario = crearUsuarioConSaldo(100);
        PrediccionRequest request = new PrediccionRequest();
        request.setPartidoId(5L);
        request.setPronostico(Pronostico.LOCAL);
        request.setMonto(10);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(estadisticasClient.admitePredicciones(5L)).thenReturn(true);
        when(prediccionRepository.findByUsuarioIdAndPartidoId(1L, 5L))
                .thenReturn(Optional.of(new Prediccion(usuario, 5L, Pronostico.EMPATE, 20)));

        assertThrows(PrediccionDuplicadaException.class, () -> prediccionService.crearPrediccion(1L, request));
    }

    @Test
    void crearPrediccion_conDatosValidos_deduceSaldoYRegistraTransaccion() {
        Usuario usuario = crearUsuarioConSaldo(100);
        PrediccionRequest request = new PrediccionRequest();
        request.setPartidoId(5L);
        request.setPronostico(Pronostico.VISITANTE);
        request.setMonto(30);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(estadisticasClient.admitePredicciones(5L)).thenReturn(true);
        when(prediccionRepository.findByUsuarioIdAndPartidoId(1L, 5L)).thenReturn(Optional.empty());
        when(prediccionRepository.save(any(Prediccion.class))).thenAnswer(inv -> {
            Prediccion p = inv.getArgument(0);
            p.setId(99L);
            return p;
        });

        PrediccionResponse respuesta = prediccionService.crearPrediccion(1L, request);

        assertThat(respuesta.getPartidoId()).isEqualTo(5L);
        assertThat(respuesta.getEstado()).isEqualTo("PENDIENTE");
        // HU13: se deduce el monto exacto (30) del saldo, como transaccion negativa
        verify(transaccionService).registrarTransaccion(eq(usuario), eq(TipoTransaccion.APUESTA), eq(-30), anyString());
    }
}
