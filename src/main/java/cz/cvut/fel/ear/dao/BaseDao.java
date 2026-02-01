package cz.cvut.fel.ear.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import cz.cvut.fel.ear.model.AbstractEntity;
import cz.cvut.fel.ear.exception.PersistenceException;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public abstract class BaseDao<T extends AbstractEntity>{

    @PersistenceContext
    protected EntityManager em;

    protected final Class<T> clazz;

    protected BaseDao(Class<T> clazz) {
        this.clazz = clazz;
    }

    public T find(Integer id) {
        return em.find(clazz, id);
    }

    public List<T> findAll() {
        return em.createQuery("SELECT e FROM " + clazz.getSimpleName() + " e", clazz)
                .getResultList();
    }

    public void persist(T entity) {
        Objects.requireNonNull(entity);
        em.persist(entity);
    }

    public void persist(Collection<T> entities) {
        try {
            Objects.requireNonNull(entities);
            entities.forEach(this::persist);
        } catch (RuntimeException e) {
            throw new PersistenceException(e);
        }
    }

    public T update(T entity) {
        try {
            Objects.requireNonNull(entity);
            return em.merge(entity);
        }catch (RuntimeException e) {
            throw new PersistenceException(e);
        }
    }

    public void remove(T entity) {
        Objects.requireNonNull(entity);
        if (em.contains(entity)) {
            em.remove(entity);
        } else {
            T toRemove = em.find(clazz, entity.getId());
            if (toRemove != null) {
                em.remove(toRemove);
            }
        }
    }

    public boolean exists(Integer id) {
        return em.find(clazz, id) != null;
    }
}
