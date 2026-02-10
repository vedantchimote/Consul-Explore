#!/bin/bash

# Wait for Consul to be ready
echo "Waiting for Consul to be ready..."
until curl -s http://localhost:8500/v1/status/leader | grep -q "8300"; do
    sleep 2
done

echo "Consul is ready. Registering services..."

# Register Inventory Service
curl -X PUT http://localhost:8500/v1/agent/service/register \
  -d @config/consul/inventory-service.json

# Register Product Service
curl -X PUT http://localhost:8500/v1/agent/service/register \
  -d @config/consul/product-service.json

# Register Order Service
curl -X PUT http://localhost:8500/v1/agent/service/register \
  -d @config/consul/order-service.json

# Register API Gateway
curl -X PUT http://localhost:8500/v1/agent/service/register \
  -d @config/consul/api-gateway.json

echo "All services registered successfully!"
