#!/bin/bash

echo "Applying Service Intentions to Consul..."
echo "========================================="

# Wait for Consul to be ready
until curl -s http://localhost:8500/v1/status/leader | grep -q "8300"; do
    echo "Waiting for Consul..."
    sleep 2
done

echo "Consul is ready. Applying intentions..."

# Apply allow intentions first
echo "1. Allowing api-gateway → product-service..."
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact \
  -d @config/consul/intentions/api-gateway-to-product.json

echo "2. Allowing api-gateway → order-service..."
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact \
  -d @config/consul/intentions/api-gateway-to-order.json

echo "3. Allowing product-service → inventory-service..."
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact \
  -d @config/consul/intentions/product-to-inventory.json

echo "4. Allowing order-service → inventory-service..."
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact \
  -d @config/consul/intentions/order-to-inventory.json

# Note: Default deny is typically configured at the Consul level
# For demo purposes, we're using explicit allow rules

echo ""
echo "========================================="
echo "Service intentions applied successfully!"
echo "View intentions in Consul UI: http://localhost:8500/ui/dc1/intentions"
