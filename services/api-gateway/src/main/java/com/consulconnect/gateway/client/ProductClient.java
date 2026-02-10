package com.consulconnect.gateway.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class ProductClient {

    private static final Logger logger = LoggerFactory.getLogger(ProductClient.class);
    private final WebClient productWebClient;

    public ProductClient(@Qualifier("productWebClient") WebClient productWebClient) {
        this.productWebClient = productWebClient;
    }

    public String getAllProducts() {
        try {
            return productWebClient
                    .get()
                    .uri("/products")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .onErrorResume(e -> {
                        logger.error("Error fetching products: {}", e.getMessage());
                        return Mono.just("{\"error\": \"Product service unavailable\"}");
                    })
                    .block();
        } catch (Exception e) {
            logger.error("Failed to fetch products: {}", e.getMessage());
            return "{\"error\": \"Product service unavailable\"}";
        }
    }

    public String getProductById(String id) {
        try {
            return productWebClient
                    .get()
                    .uri("/products/{id}", id)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .onErrorResume(e -> {
                        logger.error("Error fetching product {}: {}", id, e.getMessage());
                        return Mono.just("{\"error\": \"Product not found or service unavailable\"}");
                    })
                    .block();
        } catch (Exception e) {
            logger.error("Failed to fetch product {}: {}", id, e.getMessage());
            return "{\"error\": \"Product not found or service unavailable\"}";
        }
    }
}
