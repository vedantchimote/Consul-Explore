package com.consulconnect.inventory.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {
    private String productId;
    private int quantity;
    private int reserved;
    private LocalDateTime lastUpdated;

    public int getAvailable() {
        return quantity - reserved;
    }

    public boolean canReserve(int amount) {
        return getAvailable() >= amount;
    }

    public void reserve(int amount) {
        if (!canReserve(amount)) {
            throw new IllegalStateException("Insufficient inventory available");
        }
        this.reserved += amount;
        this.lastUpdated = LocalDateTime.now();
    }

    public void release(int amount) {
        if (amount > this.reserved) {
            throw new IllegalStateException("Cannot release more than reserved");
        }
        this.reserved -= amount;
        this.lastUpdated = LocalDateTime.now();
    }

    public void updateQuantity(int newQuantity) {
        this.quantity = newQuantity;
        this.lastUpdated = LocalDateTime.now();
    }
}
