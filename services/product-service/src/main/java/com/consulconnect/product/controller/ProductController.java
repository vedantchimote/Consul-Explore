package com.consulconnect.product.controller;

import com.consulconnect.product.client.InventoryClient;
import com.consulconnect.product.model.Product;
import com.consulconnect.product.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final InventoryClient inventoryClient;

    public ProductController(ProductRepository productRepository, InventoryClient inventoryClient) {
        this.productRepository = productRepository;
        this.inventoryClient = inventoryClient;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productRepository.findAll();
        
        // Enrich with stock levels from Inventory Service
        products.forEach(product -> {
            Integer stockLevel = inventoryClient.getStockLevel(product.getId());
            product.setStockLevel(stockLevel);
        });
        
        return ResponseEntity.ok()
                .header("X-Service-Version", getServiceVersion())
                .body(products);
    }
    
    private String getServiceVersion() {
        // This can be overridden via environment variable for v2
        return System.getenv().getOrDefault("SERVICE_VERSION", "v1");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        return productRepository.findById(id)
                .map(product -> {
                    // Enrich with stock level from Inventory Service
                    Integer stockLevel = inventoryClient.getStockLevel(product.getId());
                    product.setStockLevel(stockLevel);
                    return ResponseEntity.ok(product);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.ok(savedProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable String id, @RequestBody Product product) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        product.setId(id);
        Product updatedProduct = productRepository.save(product);
        return ResponseEntity.ok(updatedProduct);
    }
}
