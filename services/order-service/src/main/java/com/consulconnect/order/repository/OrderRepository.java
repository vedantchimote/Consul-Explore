package com.consulconnect.order.repository;

import com.consulconnect.order.model.Order;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class OrderRepository {
    
    private final Map<String, Order> orderStore = new ConcurrentHashMap<>();

    public List<Order> findAll() {
        return new ArrayList<>(orderStore.values());
    }

    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orderStore.get(id));
    }

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(UUID.randomUUID().toString());
            order.setCreatedAt(LocalDateTime.now());
        }
        order.setUpdatedAt(LocalDateTime.now());
        orderStore.put(order.getId(), order);
        return order;
    }

    public boolean existsById(String id) {
        return orderStore.containsKey(id);
    }
}
