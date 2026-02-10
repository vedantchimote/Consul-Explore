package com.consulconnect.order.client;

import com.consulconnect.order.dto.ReserveRequest;
import com.consulconnect.order.dto.ReserveResponse;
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

    public boolean reserveStock(String productId, int quantity) {
        try {
            ReserveRequest request = new ReserveRequest(quantity);
            ReserveResponse response = inventoryWebClient
                    .post()
                    .uri("/inventory/{productId}/reserve", productId)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ReserveResponse.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
            
            return response != null && response.isSuccess();
        } catch (Exception e) {
            logger.error("Failed to reserve inventory for product {}: {}", productId, e.getMessage());
            return false;
        }
    }

    public boolean releaseStock(String productId, int quantity) {
        try {
            ReserveRequest request = new ReserveRequest(quantity);
            ReserveResponse response = inventoryWebClient
                    .post()
                    .uri("/inventory/{productId}/release", productId)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ReserveResponse.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
            
            return response != null && response.isSuccess();
        } catch (Exception e) {
            logger.error("Failed to release inventory for product {}: {}", productId, e.getMessage());
            return false;
        }
    }
}
