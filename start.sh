#!/bin/bash

echo "Starting Consul Connect Service Mesh Demo..."
echo "=============================================="

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "Error: Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Docker Compose is available
if ! command -v docker-compose &> /dev/null; then
    echo "Error: docker-compose is not installed."
    exit 1
fi

echo "Building and starting services..."
docker-compose up --build -d

echo ""
echo "Waiting for services to be healthy..."
sleep 30

echo ""
echo "=============================================="
echo "Services are starting up!"
echo "=============================================="
echo ""
echo "Access points:"
echo "  - Consul UI:        http://localhost:8500"
echo "  - API Gateway:      http://localhost:8080"
echo "  - Prometheus:       http://localhost:9090"
echo "  - Jaeger UI:        http://localhost:16686"
echo "  - Grafana:          http://localhost:3000 (admin/admin)"
echo ""
echo "Test the API:"
echo "  curl http://localhost:8080/products"
echo "  curl http://localhost:8080/products/prod-001"
echo ""
echo "View logs:"
echo "  docker-compose logs -f [service-name]"
echo ""
echo "Stop services:"
echo "  docker-compose down"
echo "=============================================="
