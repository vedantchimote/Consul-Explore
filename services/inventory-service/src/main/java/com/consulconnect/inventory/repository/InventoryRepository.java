package com.consulconnect.inventory.repository;

import com.consulconnect.inventory.model.Inventory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InventoryRepository {
    
    private final Map<String, Inventory> inventoryStore = new ConcurrentHashMap<>();

    public InventoryRepository() {
        // Initialize with sample data
        initializeSampleData();
    }

    private void initializeSampleData() {
        inventoryStore.put("prod-001", new Inventory("prod-001", 100, 0, LocalDateTime.now()));
        inventoryStore.put("prod-002", new Inventory("prod-002", 50, 0, LocalDateTime.now()));
        inventoryStore.put("prod-003", new Inventory("prod-003", 200, 0, LocalDateTime.now()));
        inventoryStore.put("prod-004", new Inventory("prod-004", 75, 0, LocalDateTime.now()));
        inventoryStore.put("prod-005", new Inventory("prod-005", 150, 0, LocalDateTime.now()));
    }

    public Optional<Inventory> findByProductId(String productId) {
        return Optional.ofNullable(inventoryStore.get(productId));
    }

    public Inventory save(Inventory inventory) {
        inventoryStore.put(inventory.getProductId(), inventory);
        return inventory;
    }

    public synchronized boolean reserveStock(String productId, int amount) {
        Inventory inventory = inventoryStore.get(productId);
        if (inventory == null || !inventory.canReserve(amount)) {
            return false;
        }
        inventory.reserve(amount);
        return true;
    }

    public synchronized boolean releaseStock(String productId, int amount) {
        Inventory inventory = inventoryStore.get(productId);
        if (inventory == null) {
            return false;
        }
        try {
            inventory.release(amount);
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public boolean updateStock(String productId, int newQuantity) {
        Inventory inventory = inventoryStore.get(productId);
        if (inventory == null) {
            return false;
        }
        inventory.updateQuantity(newQuantity);
        return true;
    }
}
