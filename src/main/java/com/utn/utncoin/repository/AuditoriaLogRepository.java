package com.utn.utncoin.repository;

import com.utn.utncoin.model.AuditoriaLog;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@ApplicationScoped
public class AuditoriaLogRepository {

    @PersistenceContext(unitName = "utncoinPU")
    EntityManager em;

    public AuditoriaLog save(AuditoriaLog log) {
        if (log.getId() == null) {
            em.persist(log);
            return log;
        }
        return em.merge(log);
    }

    // HU18: orden cronologico descendente (mas reciente primero)
    public List<AuditoriaLog> findAllByOrderByFechaDesc() {
        return em.createQuery("SELECT a FROM AuditoriaLog a ORDER BY a.fecha DESC", AuditoriaLog.class)
                .getResultList();
    }
}
