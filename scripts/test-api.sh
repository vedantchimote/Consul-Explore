#!/bin/bash

echo "Testing Consul Connect Service Mesh API..."
echo "==========================================="

# Test API Gateway health
echo ""
echo "1. Testing API Gateway health..."
curl -s http://localhost:8080/health | jq .

# Test Products endpoint
echo ""
echo "2. Testing GET /products..."
curl -s http://localhost:8080/products | jq .

# Test specific product
echo ""
echo "3. Testing GET /products/prod-001..."
curl -s http://localhost:8080/products/prod-001 | jq .

# Test order creation
echo ""
echo "4. Testing POST /orders..."
curl -s -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-001",
    "items": [
      {"productId": "prod-001", "quantity": 2, "price": 1299.99}
    ]
  }' | jq .

echo ""
echo "==========================================="
echo "API tests completed!"
