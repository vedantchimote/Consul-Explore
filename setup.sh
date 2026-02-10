#!/bin/bash

echo "=========================================="
echo "Consul Connect Service Mesh Setup"
echo "=========================================="
echo ""

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check prerequisites
echo "Checking prerequisites..."

# Check Docker
if ! command -v docker &> /dev/null; then
    echo -e "${RED}✗ Docker is not installed${NC}"
    echo "  Please install Docker Desktop from https://www.docker.com/products/docker-desktop"
    exit 1
fi
echo -e "${GREEN}✓ Docker is installed${NC}"

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}✗ Docker is not running${NC}"
    echo "  Please start Docker Desktop and try again"
    exit 1
fi
echo -e "${GREEN}✓ Docker is running${NC}"

# Check Docker Compose
if ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}✗ Docker Compose is not installed${NC}"
    echo "  Please install Docker Compose"
    exit 1
fi
echo -e "${GREEN}✓ Docker Compose is installed${NC}"

# Check available disk space (need at least 10GB)
available_space=$(df -BG . | awk 'NR==2 {print $4}' | sed 's/G//')
if [ "$available_space" -lt 10 ]; then
    echo -e "${YELLOW}⚠ Warning: Low disk space (${available_space}GB available, 10GB+ recommended)${NC}"
fi

# Check available memory
if command -v free &> /dev/null; then
    available_mem=$(free -g | awk 'NR==2 {print $7}')
    if [ "$available_mem" -lt 4 ]; then
        echo -e "${YELLOW}⚠ Warning: Low memory (${available_mem}GB available, 8GB+ recommended)${NC}"
    fi
fi

# Check port availability
echo ""
echo "Checking port availability..."
ports=(8080 8500 9090 16686 3000)
port_names=("API Gateway" "Consul" "Prometheus" "Jaeger" "Grafana")

for i in "${!ports[@]}"; do
    port=${ports[$i]}
    name=${port_names[$i]}
    
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "${YELLOW}⚠ Port $port ($name) is already in use${NC}"
    else
        echo -e "${GREEN}✓ Port $port ($name) is available${NC}"
    fi
done

echo ""
echo "=========================================="
echo "Starting Services"
echo "=========================================="
echo ""

# Build and start services
echo "Building Docker images (this may take 5-10 minutes on first run)..."
docker-compose build

echo ""
echo "Starting services..."
docker-compose up -d

echo ""
echo "Waiting for services to be healthy (30 seconds)..."
sleep 30

echo ""
echo "=========================================="
echo "Verifying Services"
echo "=========================================="
echo ""

# Check Consul
if curl -s http://localhost:8500/v1/status/leader | grep -q "8300"; then
    echo -e "${GREEN}✓ Consul is running${NC}"
else
    echo -e "${RED}✗ Consul is not responding${NC}"
fi

# Check API Gateway
if curl -s http://localhost:8080/health | grep -q "UP"; then
    echo -e "${GREEN}✓ API Gateway is running${NC}"
else
    echo -e "${YELLOW}⚠ API Gateway is not ready yet (may need more time)${NC}"
fi

echo ""
echo "=========================================="
echo "Setup Complete!"
echo "=========================================="
echo ""
echo "Access Points:"
echo "  • Consul UI:        http://localhost:8500"
echo "  • API Gateway:      http://localhost:8080"
echo "  • Prometheus:       http://localhost:9090"
echo "  • Jaeger UI:        http://localhost:16686"
echo "  • Grafana:          http://localhost:3000 (admin/admin)"
echo ""
echo "Quick Test:"
echo "  curl http://localhost:8080/products"
echo ""
echo "Apply Service Mesh Configurations:"
echo "  ./scripts/apply-intentions.sh"
echo "  ./scripts/apply-traffic-config.sh"
echo ""
echo "View Logs:"
echo "  docker-compose logs -f [service-name]"
echo ""
echo "Stop Services:"
echo "  docker-compose down"
echo ""
echo "For more information, see README.md"
echo "=========================================="
