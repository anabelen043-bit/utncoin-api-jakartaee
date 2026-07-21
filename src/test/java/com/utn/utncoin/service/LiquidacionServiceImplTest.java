package com.utn.utncoin.service;

import com.utn.utncoin.dto.ResultadoPartidoNotificacion;
import com.utn.utncoin.model.EstadoPrediccion;
import com.utn.utncoin.model.Pronostico;
import com.utn.utncoin.model.Prediccion;
import com.utn.utncoin.model.TipoTransaccion;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.PrediccionRepository;
import com.utn.utncoin.service.impl.LiquidacionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidacionServiceImplTest {

    @Mock private PrediccionRepository prediccionRepository;
    @Mock private TransaccionService transaccionService;

    @InjectMocks
    private LiquidacionServiceImpl liquidacionService;

    @Test
    void liquidar_prediccionAcertada_acreditaMontoPorCuota() {
        Usuario usuario = new Usuario("Juan", "juan@utn.edu.ar", "hash");
        usuario.setId(1L);

        Prediccion acertada = new Prediccion(usuario, 10L, Pronostico.LOCAL, 50);

        when(prediccionRepository.findByPartidoIdAndEstado(10L, EstadoPrediccion.PENDIENTE))
                .thenReturn(List.of(acertada));

        ResultadoPartidoNotificacion notificacion = new ResultadoPartidoNotificacion();
        notificacion.setPartidoId(10L);
        notificacion.setResultadoOficial(Pronostico.LOCAL);
        notificacion.setCuotaGanadora(BigDecimal.valueOf(2.0));

        liquidacionService.liquidarPredicciones(notificacion);

        assertThat(acertada.getEstado()).isEqualTo(EstadoPrediccion.GANADA);
        // HU14: monto apostado (50) * cuota (2.0) = 100
        verify(transaccionService).registrarTransaccion(eq(usuario), eq(TipoTransaccion.PREMIO), eq(100), anyString());
        verify(prediccionRepository).save(acertada);
    }

    @Test
    void liquidar_prediccionIncorrecta_noAcreditaNadaYQuedaPerdida() {
        Usuario usuario = new Usuario("Juan", "juan@utn.edu.ar", "hash");
        usuario.setId(1L);

        Prediccion incorrecta = new Prediccion(usuario, 10L, Pronostico.VISITANTE, 50);

        when(prediccionRepository.findByPartidoIdAndEstado(10L, EstadoPrediccion.PENDIENTE))
                .thenReturn(List.of(incorrecta));

        ResultadoPartidoNotificacion notificacion = new ResultadoPartidoNotificacion();
        notificacion.setPartidoId(10L);
        notificacion.setResultadoOficial(Pronostico.LOCAL);
        notificacion.setCuotaGanadora(BigDecimal.valueOf(2.0));

        liquidacionService.liquidarPredicciones(notificacion);

        assertThat(incorrecta.getEstado()).isEqualTo(EstadoPrediccion.PERDIDA);
        verify(transaccionService, never()).registrarTransaccion(any(), any(), any(), anyString());
    }
}
