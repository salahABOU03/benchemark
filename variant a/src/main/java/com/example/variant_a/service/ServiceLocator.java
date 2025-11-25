package com.example.variant_a.service;

import com.example.variant_a.repository.CategoryRepository;
import com.example.variant_a.repository.ItemRepository;

import jakarta.persistence.EntityManager;

public class ServiceLocator {
    
    private static ServiceLocator instance;
    
    private CategoryRepository categoryRepository;
    private ItemRepository itemRepository;
    private TransactionManager transactionManager;
    
    private ServiceLocator() {}
    
    public static void initialize(EntityManager entityManager) {
        if (instance == null) {
            instance = new ServiceLocator();
            instance.categoryRepository = new CategoryRepository(entityManager);
            instance.itemRepository = new ItemRepository(entityManager);
            instance.transactionManager = new TransactionManager(entityManager);
        }
    }
    
    public static ServiceLocator getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ServiceLocator not initialized");
        }
        return instance;
    }
    
    public CategoryRepository getCategoryRepository() {
        return categoryRepository;
    }
    
    public ItemRepository getItemRepository() {
        return itemRepository;
    }
    
    public TransactionManager getTransactionManager() {
        return transactionManager;
    }
}
