package com.utn.utncoin.service;

import com.utn.utncoin.config.AppConfig;
import com.utn.utncoin.dto.AuthResponse;
import com.utn.utncoin.dto.LoginRequest;
import com.utn.utncoin.dto.RegistroRequest;
import com.utn.utncoin.exception.CorreoYaRegistradoException;
import com.utn.utncoin.exception.CredencialesInvalidasException;
import com.utn.utncoin.exception.DatosInvalidosException;
import com.utn.utncoin.model.TipoTransaccion;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.UsuarioRepository;
import com.utn.utncoin.security.JwtService;
import com.utn.utncoin.security.PasswordEncoder;
import com.utn.utncoin.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private TransaccionService transaccionService;
    // En Jakarta EE los valores de application.properties llegan por AppConfig,
    // asi que se mockea igual que cualquier otra dependencia (antes: ReflectionTestUtils)
    @Mock private AppConfig config;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registrar_conContrasenasQueNoCoinciden_lanzaDatosInvalidos() {
        RegistroRequest request = new RegistroRequest();
        request.setNombre("Juan");
        request.setCorreo("juan@utn.edu.ar");
        request.setPassword("password123");
        request.setConfirmarPassword("otraPassword123");

        assertThrows(DatosInvalidosException.class, () -> authService.registrar(request));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_conCorreoYaRegistrado_lanzaExcepcion() {
        RegistroRequest request = new RegistroRequest();
        request.setNombre("Juan");
        request.setCorreo("juan@utn.edu.ar");
        request.setPassword("password123");
        request.setConfirmarPassword("password123");

        when(usuarioRepository.existsByCorreo("juan@utn.edu.ar")).thenReturn(true);

        assertThrows(CorreoYaRegistradoException.class, () -> authService.registrar(request));
    }

    @Test
    void registrar_conDatosValidos_otorgaSaldoInicialDe10() {
        RegistroRequest request = new RegistroRequest();
        request.setNombre("Juan");
        request.setCorreo("juan@utn.edu.ar");
        request.setPassword("password123");
        request.setConfirmarPassword("password123");

        when(config.getSaldoInicial()).thenReturn(10);
        when(usuarioRepository.existsByCorreo(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hash-seguro");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtService.generarToken(any(), anyString(), anyString())).thenReturn("token-jwt");

        AuthResponse respuesta = authService.registrar(request);

        assertThat(respuesta.getToken()).isEqualTo("token-jwt");
        // HU1 - criterio 4: se otorgan 10 UTNGolCoins mediante una transaccion automatica
        verify(transaccionService).registrarTransaccion(any(Usuario.class),
                eq(TipoTransaccion.REGISTRO_INICIAL), eq(10), anyString());
    }

    @Test
    void login_conCredencialesInvalidas_lanzaExcepcion() {
        LoginRequest request = new LoginRequest();
        request.setCorreo("juan@utn.edu.ar");
        request.setPassword("incorrecta");

        Usuario usuario = new Usuario("Juan", "juan@utn.edu.ar", "hash-real");
        when(usuarioRepository.findByCorreo("juan@utn.edu.ar")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("incorrecta", "hash-real")).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class, () -> authService.login(request));
    }

    @Test
    void login_primeraVezEnElDia_otorgaBonoDiario() {
        LoginRequest request = new LoginRequest();
        request.setCorreo("juan@utn.edu.ar");
        request.setPassword("password123");

        Usuario usuario = new Usuario("Juan", "juan@utn.edu.ar", "hash-real");
        usuario.setId(1L);
        usuario.setSaldo(0);
        usuario.setUltimoBonoDiario(null); // aun no cobro el bono hoy

        when(config.getBonoDiario()).thenReturn(1);
        when(usuarioRepository.findByCorreo("juan@utn.edu.ar")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("password123", "hash-real")).thenReturn(true);
        when(jwtService.generarToken(any(), anyString(), anyString())).thenReturn("token-jwt");

        authService.login(request);

        // HU2 - criterio 3: transferencia diaria de 1 UTNGolCoin
        verify(transaccionService).registrarTransaccion(eq(usuario),
                eq(TipoTransaccion.BONO_DIARIO), eq(1), anyString());
        assertThat(usuario.getUltimoBonoDiario()).isEqualTo(LocalDate.now());
    }

    @Test
    void login_siYaCobroElBonoHoy_noLoOtorgaDeNuevo() {
        LoginRequest request = new LoginRequest();
        request.setCorreo("juan@utn.edu.ar");
        request.setPassword("password123");

        Usuario usuario = new Usuario("Juan", "juan@utn.edu.ar", "hash-real");
        usuario.setId(1L);
        usuario.setUltimoBonoDiario(LocalDate.now()); // ya cobro hoy

        when(usuarioRepository.findByCorreo("juan@utn.edu.ar")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("password123", "hash-real")).thenReturn(true);
        when(jwtService.generarToken(any(), anyString(), anyString())).thenReturn("token-jwt");

        authService.login(request);

        verify(transaccionService, never()).registrarTransaccion(any(), eq(TipoTransaccion.BONO_DIARIO), any(), anyString());
    }
}
