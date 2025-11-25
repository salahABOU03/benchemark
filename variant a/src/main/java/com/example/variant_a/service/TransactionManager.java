package com.example.variant_a.service;

import java.util.function.Consumer;
import java.util.function.Function;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class TransactionManager {
    
    private final EntityManager entityManager;

    public TransactionManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Execute a function within a transaction and return a result
     */
    public <T> T executeInTransaction(Function<EntityManager, T> function) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            T result = function.apply(entityManager);
            transaction.commit();
            return result;
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Transaction failed", e);
        }
    }

    /**
     * Execute a consumer within a transaction (no return value)
     */
    public void executeInTransaction(Consumer<EntityManager> consumer) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            consumer.accept(entityManager);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Transaction failed", e);
        }
    }

    /**
     * Execute a function without transaction (for read-only operations)
     */
    public <T> T executeWithoutTransaction(Function<EntityManager, T> function) {
        return function.apply(entityManager);
    }
}
