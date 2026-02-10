#!/bin/bash

echo "=========================================="
echo "Consul Connect Service Mesh Teardown"
echo "=========================================="
echo ""

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Ask for confirmation
read -p "This will stop and remove all containers. Continue? (y/N) " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Teardown cancelled."
    exit 0
fi

echo ""
echo "Stopping services..."
docker-compose down

echo ""
read -p "Remove all data volumes? This will delete all stored data. (y/N) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "Removing volumes..."
    docker-compose down -v
    echo -e "${GREEN}✓ All data removed${NC}"
else
    echo -e "${YELLOW}⚠ Data volumes preserved${NC}"
fi

echo ""
read -p "Remove Docker images? This will require rebuilding on next start. (y/N) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "Removing images..."
    docker-compose down --rmi local
    echo -e "${GREEN}✓ Images removed${NC}"
else
    echo -e "${YELLOW}⚠ Images preserved${NC}"
fi

echo ""
echo "=========================================="
echo "Teardown Complete!"
echo "=========================================="
echo ""
echo "To start again, run:"
echo "  ./setup.sh"
echo "  or"
echo "  ./start.sh"
echo "=========================================="
