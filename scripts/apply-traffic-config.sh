#!/bin/bash

echo "Applying Traffic Management Configurations..."
echo "=============================================="

# Wait for Consul
until curl -s http://localhost:8500/v1/status/leader | grep -q "8300"; do
    echo "Waiting for Consul..."
    sleep 2
done

echo "Applying service resolver for product-service..."
curl -s -X PUT http://localhost:8500/v1/config \
  -d @config/consul/traffic/service-resolver-product.json

echo ""
echo "Applying service router for product-service..."
curl -s -X PUT http://localhost:8500/v1/config \
  -d @config/consul/traffic/service-router-product.json

echo ""
echo "Applying traffic splitter for product-service (90% v1, 10% v2)..."
curl -s -X PUT http://localhost:8500/v1/config \
  -d @config/consul/traffic/service-splitter-product.json

echo ""
echo "Traffic management configurations applied!"
echo "Test with: curl -H 'X-Version: v2' http://localhost:8080/products"
