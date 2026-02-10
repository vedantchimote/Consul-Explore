package com.consulconnect.order.controller;

import com.consulconnect.order.client.InventoryClient;
import com.consulconnect.order.model.Order;
import com.consulconnect.order.model.OrderItem;
import com.consulconnect.order.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    public OrderController(OrderRepository orderRepository, InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        // Try to reserve inventory for all items
        for (OrderItem item : order.getItems()) {
            boolean reserved = inventoryClient.reserveStock(item.getProductId(), item.getQuantity());
            if (!reserved) {
                // Rollback previous reservations
                rollbackReservations(order.getItems(), item);
                
                Map<String, String> error = new HashMap<>();
                error.put("error", "Failed to reserve inventory for product: " + item.getProductId());
                return ResponseEntity.badRequest().body(error);
            }
        }

        // Calculate total amount
        BigDecimal total = order.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        order.setTotalAmount(total);
        order.setStatus(Order.OrderStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable String id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> statusUpdate) {
        
        return orderRepository.findById(id)
                .map(order -> {
                    try {
                        Order.OrderStatus newStatus = Order.OrderStatus.valueOf(statusUpdate.get("status"));
                        order.setStatus(newStatus);
                        Order updatedOrder = orderRepository.save(order);
                        return ResponseEntity.ok(updatedOrder);
                    } catch (IllegalArgumentException e) {
                        Map<String, String> error = new HashMap<>();
                        error.put("error", "Invalid status value");
                        return ResponseEntity.badRequest().body(error);
                    }
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private void rollbackReservations(List<OrderItem> items, OrderItem failedItem) {
        for (OrderItem item : items) {
            if (item.equals(failedItem)) {
                break;
            }
            inventoryClient.releaseStock(item.getProductId(), item.getQuantity());
        }
    }
}
