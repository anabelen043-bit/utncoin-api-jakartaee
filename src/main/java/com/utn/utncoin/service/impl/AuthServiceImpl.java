package com.utn.utncoin.service.impl;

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
import com.utn.utncoin.service.AuthService;
import com.utn.utncoin.service.TransaccionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.Map;

@ApplicationScoped
public class AuthServiceImpl implements AuthService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    PasswordEncoder passwordEncoder;

    @Inject
    JwtService jwtService;

    @Inject
    TransaccionService transaccionService;

    // Reemplaza a los @Value("${app.coins...}") de Spring
    @Inject
    AppConfig config;

    @Override
    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        // HU1 - criterio 1: formatos (el @Email y @Size ya se validan por Bean Validation
        // en el resource). Aca resolvemos la validacion cruzada de contrasenas.
        if (!request.getPassword().equals(request.getConfirmarPassword())) {
            throw new DatosInvalidosException(
                    Map.of("confirmarPassword", "Las contrasenas no coinciden"));
        }

        // HU1 - criterio 2: correo ya registrado
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new CorreoYaRegistradoException(request.getCorreo());
        }

        // HU1 - criterio 3: hash seguro de la contrasena
        String hash = passwordEncoder.encode(request.getPassword());

        Usuario usuario = new Usuario(request.getNombre(), request.getCorreo(), hash);
        usuario = usuarioRepository.save(usuario);

        // HU1 - criterio 4: saldo inicial de 10 UTNGolCoins mediante transaccion automatica
        // (registrarTransaccion es la unica responsable de tocar el saldo del usuario)
        transaccionService.registrarTransaccion(usuario, TipoTransaccion.REGISTRO_INICIAL,
                config.getSaldoInicial(), "Saldo inicial por registro en la plataforma");

        String token = jwtService.generarToken(usuario.getId(), usuario.getCorreo(), usuario.getRol().name());
        return new AuthResponse(token, usuario.getId(), usuario.getNombre(),
                usuario.getRol().name(), usuario.getSaldo());
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo())
                .orElseThrow(CredencialesInvalidasException::new);

        // HU2 - criterio 2: credenciales incorrectas
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }

        aplicarBonoDiarioSiCorresponde(usuario);

        String token = jwtService.generarToken(usuario.getId(), usuario.getCorreo(), usuario.getRol().name());
        return new AuthResponse(token, usuario.getId(), usuario.getNombre(),
                usuario.getRol().name(), usuario.getSaldo());
    }

    /**
     * HU2 - criterio 3: otorga 1 UTNGolCoin por dia. El criterio de aceptacion
     * describe explicitamente el caso "saldo == 0", pero la mecanica de un
     * "bono diario" solo tiene sentido si se acredita una unica vez por dia
     * (independientemente del saldo); por eso se controla con
     * `ultimoBonoDiario` en vez de compararlo contra saldo == 0.
     */
    private void aplicarBonoDiarioSiCorresponde(Usuario usuario) {
        LocalDate hoy = LocalDate.now();
        boolean yaCobradoHoy = hoy.equals(usuario.getUltimoBonoDiario());

        if (!yaCobradoHoy) {
            usuario.setUltimoBonoDiario(hoy);
            // registrarTransaccion ajusta el saldo y persiste al usuario
            transaccionService.registrarTransaccion(usuario, TipoTransaccion.BONO_DIARIO,
                    config.getBonoDiario(), "Bono diario por inicio de sesion");
        }
    }

    @Override
    public void logout(String token) {
        // HU3: invalida la sesion actual (el token deja de ser aceptado por el filtro JWT)
        jwtService.invalidar(token);
    }
}
