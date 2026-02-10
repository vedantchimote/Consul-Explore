package com.consulconnect.gateway.controller;

import com.consulconnect.gateway.client.OrderClient;
import com.consulconnect.gateway.client.ProductClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class GatewayController {

    private final ProductClient productClient;
    private final OrderClient orderClient;

    public GatewayController(ProductClient productClient, OrderClient orderClient) {
        this.productClient = productClient;
        this.orderClient = orderClient;
    }

    @GetMapping(value = "/products", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getAllProducts() {
        String response = productClient.getAllProducts();
        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/products/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getProductById(@PathVariable String id) {
        String response = productClient.getProductById(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/orders", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> createOrder(@RequestBody String orderJson) {
        String response = orderClient.createOrder(orderJson);
        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/orders/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getOrderById(@PathVariable String id) {
        String response = orderClient.getOrderById(id);
        return ResponseEntity.ok(response);
    }
}
