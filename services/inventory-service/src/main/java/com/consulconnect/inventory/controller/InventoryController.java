package com.consulconnect.inventory.controller;

import com.consulconnect.inventory.dto.ReserveRequest;
import com.consulconnect.inventory.dto.UpdateStockRequest;
import com.consulconnect.inventory.model.Inventory;
import com.consulconnect.inventory.repository.InventoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    public InventoryController(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getInventory(@PathVariable String productId) {
        return inventoryRepository.findByProductId(productId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{productId}/reserve")
    public ResponseEntity<Map<String, Object>> reserveStock(
            @PathVariable String productId,
            @RequestBody ReserveRequest request) {
        
        boolean success = inventoryRepository.reserveStock(productId, request.getAmount());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("productId", productId);
        response.put("amount", request.getAmount());
        
        if (success) {
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Insufficient inventory or product not found");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{productId}/release")
    public ResponseEntity<Map<String, Object>> releaseStock(
            @PathVariable String productId,
            @RequestBody ReserveRequest request) {
        
        boolean success = inventoryRepository.releaseStock(productId, request.getAmount());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("productId", productId);
        response.put("amount", request.getAmount());
        
        if (success) {
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Cannot release stock or product not found");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{productId}")
    public ResponseEntity<Map<String, Object>> updateStock(
            @PathVariable String productId,
            @RequestBody UpdateStockRequest request) {
        
        boolean success = inventoryRepository.updateStock(productId, request.getQuantity());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("productId", productId);
        response.put("newQuantity", request.getQuantity());
        
        if (success) {
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Product not found");
            return ResponseEntity.notFound().build();
        }
    }
}
