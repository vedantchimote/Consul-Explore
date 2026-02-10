package com.consulconnect.product.client;

import com.consulconnect.product.dto.InventoryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class InventoryClient {

    private static final Logger logger = LoggerFactory.getLogger(InventoryClient.class);
    private final WebClient inventoryWebClient;

    public InventoryClient(WebClient inventoryWebClient) {
        this.inventoryWebClient = inventoryWebClient;
    }

    public Integer getStockLevel(String productId) {
        try {
            InventoryResponse response = inventoryWebClient
                    .get()
                    .uri("/inventory/{productId}", productId)
                    .retrieve()
                    .bodyToMono(InventoryResponse.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
            
            return response != null ? response.getAvailable() : null;
        } catch (Exception e) {
            logger.error("Failed to fetch inventory for product {}: {}", productId, e.getMessage());
            return null;
        }
    }
}
