package com.utn.utncoin.service.impl;

import com.utn.utncoin.dto.RankingItemResponse;
import com.utn.utncoin.model.EstadoPrediccion;
import com.utn.utncoin.model.Usuario;
import com.utn.utncoin.repository.PrediccionRepository;
import com.utn.utncoin.repository.UsuarioRepository;
import com.utn.utncoin.service.RankingService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Comparator;
import java.util.List;

@ApplicationScoped
public class RankingServiceImpl implements RankingService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    PrediccionRepository prediccionRepository;

    @Override
    public List<RankingItemResponse> obtenerRanking() {
        List<Usuario> usuarios = usuarioRepository.findAllByOrderBySaldoDesc();

        // HU15 - criterio: orden descendente por saldo, desempate por predicciones acertadas
        return usuarios.stream()
                .map(u -> {
                    long acertadas = prediccionRepository.countByUsuarioIdAndEstado(
                            u.getId(), EstadoPrediccion.GANADA);
                    return new RankingItemResponse(u.getNombre(), u.getSaldo(), acertadas);
                })
                .sorted(Comparator
                        .comparing(RankingItemResponse::getSaldo, Comparator.reverseOrder())
                        .thenComparing(RankingItemResponse::getPrediccionesAcertadas, Comparator.reverseOrder()))
                .toList();
    }
}
