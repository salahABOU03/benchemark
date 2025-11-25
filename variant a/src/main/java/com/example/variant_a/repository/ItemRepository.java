package com.example.variant_a.repository;

import com.example.variant_a.entity.Item;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Optional;

public class ItemRepository {

    private EntityManager entityManager;

    private boolean useJoinFetch = Boolean.parseBoolean(System.getenv().getOrDefault("USE_JOIN_FETCH", "false"));

    public ItemRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Optional<Item> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Item.class, id));
    }

    public List<Item> findAll(int page, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Item> cq = cb.createQuery(Item.class);
        Root<Item> root = cq.from(Item.class);
        cq.orderBy(cb.asc(root.get("id")));
        TypedQuery<Item> query = entityManager.createQuery(cq);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        return query.getResultList();
    }

    public List<Item> findByCategoryId(Long categoryId, int page, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Item> cq = cb.createQuery(Item.class);
        Root<Item> root = cq.from(Item.class);
        if (useJoinFetch) {
            root.fetch("category", jakarta.persistence.criteria.JoinType.LEFT);
        }
        cq.where(cb.equal(root.get("category").get("id"), categoryId));
        cq.orderBy(cb.asc(root.get("id")));
        TypedQuery<Item> query = entityManager.createQuery(cq);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        return query.getResultList();
    }

    public Item save(Item item) {
        if (item.getId() == null) {
            entityManager.persist(item);
            return item;
        } else {
            return entityManager.merge(item);
        }
    }

    public void delete(Item item) {
        entityManager.remove(entityManager.contains(item) ? item : entityManager.merge(item));
    }

    public long count() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Item> root = cq.from(Item.class);
        cq.select(cb.count(root));
        return entityManager.createQuery(cq).getSingleResult();
    }

    public long countByCategoryId(Long categoryId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Item> root = cq.from(Item.class);
        cq.where(cb.equal(root.get("category").get("id"), categoryId));
        cq.select(cb.count(root));
        return entityManager.createQuery(cq).getSingleResult();
    }
}
