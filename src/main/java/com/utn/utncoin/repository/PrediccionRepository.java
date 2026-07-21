package com.utn.utncoin.repository;

import com.utn.utncoin.model.EstadoPrediccion;
import com.utn.utncoin.model.Prediccion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PrediccionRepository {

    @PersistenceContext(unitName = "utncoinPU")
    EntityManager em;

    public Prediccion save(Prediccion prediccion) {
        if (prediccion.getId() == null) {
            em.persist(prediccion);
            return prediccion;
        }
        return em.merge(prediccion);
    }

    // HU13: valida que no exista ya una prediccion del usuario para ese partido
    public Optional<Prediccion> findByUsuarioIdAndPartidoId(Long usuarioId, Long partidoId) {
        return em.createQuery(
                        "SELECT p FROM Prediccion p WHERE p.usuario.id = :usuarioId AND p.partidoId = :partidoId",
                        Prediccion.class)
                .setParameter("usuarioId", usuarioId)
                .setParameter("partidoId", partidoId)
                .getResultStream()
                .findFirst();
    }

    // HU16: predicciones de un usuario
    public List<Prediccion> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId) {
        return em.createQuery(
                        "SELECT p FROM Prediccion p WHERE p.usuario.id = :usuarioId ORDER BY p.fechaCreacion DESC",
                        Prediccion.class)
                .setParameter("usuarioId", usuarioId)
                .getResultList();
    }

    // HU10/HU14: todas las predicciones de un partido, para liquidar cuando llega el resultado
    public List<Prediccion> findByPartidoIdAndEstado(Long partidoId, EstadoPrediccion estado) {
        return em.createQuery(
                        "SELECT p FROM Prediccion p WHERE p.partidoId = :partidoId AND p.estado = :estado",
                        Prediccion.class)
                .setParameter("partidoId", partidoId)
                .setParameter("estado", estado)
                .getResultList();
    }

    // HU15: para desempatar el ranking por predicciones acertadas
    public long countByUsuarioIdAndEstado(Long usuarioId, EstadoPrediccion estado) {
        return em.createQuery(
                        "SELECT COUNT(p) FROM Prediccion p WHERE p.usuario.id = :usuarioId AND p.estado = :estado",
                        Long.class)
                .setParameter("usuarioId", usuarioId)
                .setParameter("estado", estado)
                .getSingleResult();
    }
}
