package com.utn.utncoin.repository;

import com.utn.utncoin.model.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

/**
 * Antes era una interfaz de Spring Data JPA; ahora es un repositorio
 * manual con EntityManager y consultas JPQL equivalentes.
 */
@ApplicationScoped
public class UsuarioRepository {

    @PersistenceContext(unitName = "utncoinPU")
    EntityManager em;

    public Usuario save(Usuario usuario) {
        if (usuario.getId() == null) {
            em.persist(usuario);
            return usuario;
        }
        return em.merge(usuario);
    }

    public Optional<Usuario> findById(Long id) {
        return Optional.ofNullable(em.find(Usuario.class, id));
    }

    public Optional<Usuario> findByCorreo(String correo) {
        return em.createQuery("SELECT u FROM Usuario u WHERE u.correo = :correo", Usuario.class)
                .setParameter("correo", correo)
                .getResultStream()
                .findFirst();
    }

    public boolean existsByCorreo(String correo) {
        Long total = em.createQuery("SELECT COUNT(u) FROM Usuario u WHERE u.correo = :correo", Long.class)
                .setParameter("correo", correo)
                .getSingleResult();
        return total > 0;
    }

    public List<Usuario> findAll() {
        return em.createQuery("SELECT u FROM Usuario u", Usuario.class).getResultList();
    }

    // HU15: ranking por saldo desc, desempate por predicciones acertadas se resuelve en el service
    public List<Usuario> findAllByOrderBySaldoDesc() {
        return em.createQuery("SELECT u FROM Usuario u ORDER BY u.saldo DESC", Usuario.class)
                .getResultList();
    }
}
