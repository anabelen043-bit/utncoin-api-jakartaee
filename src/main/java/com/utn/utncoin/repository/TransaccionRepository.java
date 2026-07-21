package com.utn.utncoin.repository;

import com.utn.utncoin.model.Transaccion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@ApplicationScoped
public class TransaccionRepository {

    @PersistenceContext(unitName = "utncoinPU")
    EntityManager em;

    public Transaccion save(Transaccion transaccion) {
        if (transaccion.getId() == null) {
            em.persist(transaccion);
            return transaccion;
        }
        return em.merge(transaccion);
    }

    // HU12: historial ordenado, mas reciente primero
    public List<Transaccion> findByUsuarioIdOrderByFechaDesc(Long usuarioId) {
        return em.createQuery(
                        "SELECT t FROM Transaccion t WHERE t.usuario.id = :usuarioId ORDER BY t.fecha DESC",
                        Transaccion.class)
                .setParameter("usuarioId", usuarioId)
                .getResultList();
    }
}
