package com.consulconnect.gateway.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class OrderClient {

    private static final Logger logger = LoggerFactory.getLogger(OrderClient.class);
    private final WebClient orderWebClient;

    public OrderClient(@Qualifier("orderWebClient") WebClient orderWebClient) {
        this.orderWebClient = orderWebClient;
    }

    public String createOrder(String orderJson) {
        try {
            return orderWebClient
                    .post()
                    .uri("/orders")
                    .bodyValue(orderJson)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .onErrorResume(e -> {
                        logger.error("Error creating order: {}", e.getMessage());
                        return Mono.just("{\"error\": \"Order service unavailable\"}");
                    })
                    .block();
        } catch (Exception e) {
            logger.error("Failed to create order: {}", e.getMessage());
            return "{\"error\": \"Order service unavailable\"}";
        }
    }

    public String getOrderById(String id) {
        try {
            return orderWebClient
                    .get()
                    .uri("/orders/{id}", id)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .onErrorResume(e -> {
                        logger.error("Error fetching order {}: {}", id, e.getMessage());
                        return Mono.just("{\"error\": \"Order not found or service unavailable\"}");
                    })
                    .block();
        } catch (Exception e) {
            logger.error("Failed to fetch order {}: {}", id, e.getMessage());
            return "{\"error\": \"Order not found or service unavailable\"}";
        }
    }
}
