package com.consulconnect.product.repository;

import com.consulconnect.product.model.Product;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ProductRepository {
    
    private final Map<String, Product> productStore = new ConcurrentHashMap<>();

    public ProductRepository() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        LocalDateTime now = LocalDateTime.now();
        
        productStore.put("prod-001", new Product(
            "prod-001", "Laptop Pro", "High-performance laptop", 
            new BigDecimal("1299.99"), "Electronics", now, now, null
        ));
        
        productStore.put("prod-002", new Product(
            "prod-002", "Wireless Mouse", "Ergonomic wireless mouse", 
            new BigDecimal("29.99"), "Electronics", now, now, null
        ));
        
        productStore.put("prod-003", new Product(
            "prod-003", "Office Chair", "Comfortable office chair", 
            new BigDecimal("249.99"), "Furniture", now, now, null
        ));
        
        productStore.put("prod-004", new Product(
            "prod-004", "Desk Lamp", "LED desk lamp", 
            new BigDecimal("39.99"), "Furniture", now, now, null
        ));
        
        productStore.put("prod-005", new Product(
            "prod-005", "Notebook Set", "Premium notebook set", 
            new BigDecimal("19.99"), "Stationery", now, now, null
        ));
    }

    public List<Product> findAll() {
        return new ArrayList<>(productStore.values());
    }

    public Optional<Product> findById(String id) {
        return Optional.ofNullable(productStore.get(id));
    }

    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(UUID.randomUUID().toString());
            product.setCreatedAt(LocalDateTime.now());
        }
        product.setUpdatedAt(LocalDateTime.now());
        productStore.put(product.getId(), product);
        return product;
    }

    public boolean existsById(String id) {
        return productStore.containsKey(id);
    }
}
