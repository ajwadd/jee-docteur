package com.clinicmanager.repository;

import com.clinicmanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.Optional;

/**
 * Repository générique implémentant les opérations CRUD de base.
 * 
 * Pattern Open/Close appliqué :
 *   - Le Repository ne crée NI ne ferme l'EntityManager.
 *   - Il récupère l'EM courant via JPAUtil.getEntityManager().
 *   - La gestion du cycle de vie de l'EM est assurée par EntityManagerFilter.
 *   - La gestion des transactions est assurée par la couche Service.
 *
 * @param <T>  Le type de l'entité JPA
 */
public abstract class GenericRepository<T> {

    private final Class<T> entityClass;

    @SuppressWarnings("unchecked")
    public GenericRepository() {
        // Récupère le type générique T à l'exécution
        this.entityClass = (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass())
                .getActualTypeArguments()[0];
    }

    /**
     * Retourne l'EntityManager courant (géré par EntityManagerFilter).
     * Ne jamais appeler em.close() dans un Repository.
     */
    protected EntityManager getEntityManager() {
        return JPAUtil.getEntityManager();
    }

    /**
     * Persiste une nouvelle entité ou fusionne une entité détachée.
     * La transaction doit être ouverte par le Service appelant.
     */
    public T save(T entity) {
        EntityManager em = getEntityManager();
        return em.merge(entity);
    }

    /**
     * Persiste une nouvelle entité (INSERT uniquement).
     * La transaction doit être ouverte par le Service appelant.
     */
    public void persist(T entity) {
        EntityManager em = getEntityManager();
        em.persist(entity);
    }

    /**
     * Recherche une entité par son identifiant primaire.
     */
    public Optional<T> findById(Long id) {
        EntityManager em = getEntityManager();
        T entity = em.find(entityClass, id);
        return Optional.ofNullable(entity);
    }

    /**
     * Retourne toutes les entités de ce type.
     */
    public List<T> findAll() {
        EntityManager em = getEntityManager();
        String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
        return em.createQuery(jpql, entityClass).getResultList();
    }

    /**
     * Supprime une entité par son identifiant.
     * La transaction doit être ouverte par le Service appelant.
     */
    public void delete(Long id) {
        EntityManager em = getEntityManager();
        T entity = em.find(entityClass, id);
        if (entity != null) {
            em.remove(entity);
        }
    }

    /**
     * Supprime une entité managée.
     * La transaction doit être ouverte par le Service appelant.
     */
    public void delete(T entity) {
        EntityManager em = getEntityManager();
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }

    /**
     * Exécute une requête JPQL typée retournant un résultat unique optionnel.
     */
    protected Optional<T> findSingleResult(String jpql, Object... params) {
        EntityManager em = getEntityManager();
        TypedQuery<T> query = em.createQuery(jpql, entityClass);
        for (int i = 0; i < params.length; i += 2) {
            query.setParameter((String) params[i], params[i + 1]);
        }
        List<T> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Exécute une requête JPQL typée retournant une liste de résultats.
     */
    protected List<T> findByQuery(String jpql, Object... params) {
        EntityManager em = getEntityManager();
        TypedQuery<T> query = em.createQuery(jpql, entityClass);
        for (int i = 0; i < params.length; i += 2) {
            query.setParameter((String) params[i], params[i + 1]);
        }
        return query.getResultList();
    }

    /**
     * Exécute un comptage JPQL retournant le nombre d'entités.
     */
    protected long countByQuery(String jpql, Object... params) {
        EntityManager em = getEntityManager();
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        for (int i = 0; i < params.length; i += 2) {
            query.setParameter((String) params[i], params[i + 1]);
        }
        return query.getSingleResult();
    }
}
