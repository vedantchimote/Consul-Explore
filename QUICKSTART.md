# Quick Start Guide

Get the Consul Connect Service Mesh demo running in 5 minutes!

## Prerequisites

- Docker Desktop installed and running
- 8GB RAM available
- 10GB free disk space

## Step 1: Start the System

**Windows:**
```cmd
setup.bat
```

**Linux/Mac:**
```bash
chmod +x setup.sh
./setup.sh
```

Wait 30-60 seconds for all services to start.

## Step 2: Verify Services

Open Consul UI to see all services:
```
http://localhost:8500
```

You should see:
- ✓ api-gateway
- ✓ product-service
- ✓ order-service
- ✓ inventory-service

## Step 3: Test the API

```bash
# Get all products
curl http://localhost:8080/products

# Get specific product with stock level
curl http://localhost:8080/products/prod-001

# Create an order
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-001",
    "items": [
      {"productId": "prod-001", "quantity": 2, "price": 1299.99}
    ]
  }'
```

## Step 4: Apply Service Mesh Features

### Enable Zero-Trust Security

```bash
# Windows
scripts\apply-intentions.bat

# Linux/Mac
chmod +x scripts/apply-intentions.sh
./scripts/apply-intentions.sh
```

This configures service-to-service authorization.

### Enable Traffic Management

```bash
# Windows
scripts\apply-traffic-config.bat

# Linux/Mac
chmod +x scripts/apply-traffic-config.sh
./scripts/apply-traffic-config.sh
```

This enables:
- Header-based routing
- Traffic splitting (90% v1, 10% v2)
- Automatic failover

## Step 5: Explore Observability

### Metrics (Prometheus)
```
http://localhost:9090
```

Try this query:
```
rate(envoy_http_downstream_rq_total[5m])
```

### Distributed Tracing (Jaeger)
```
http://localhost:16686
```

1. Select service: `api-gateway`
2. Click "Find Traces"
3. Click on a trace to see the full request flow

### Dashboards (Grafana)
```
http://localhost:3000
Username: admin
Password: admin
```

View the "Service Mesh Overview" dashboard.

## Step 6: Test Advanced Features

### Test Traffic Routing

```bash
# Route to v2 with header
curl -H "X-Version: v2" http://localhost:8080/products

# Default routing (90% v1, 10% v2)
for i in {1..10}; do 
  curl -s http://localhost:8080/products | head -1
done
```

### Test Failover

```bash
# Stop v1
docker-compose stop product-service

# Requests automatically failover to v2
curl http://localhost:8080/products

# Restart v1
docker-compose start product-service
```

## Common Commands

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f product-service

# Sidecar proxy
docker-compose logs -f product-sidecar
```

### Check Service Health
```bash
# Via Consul API
curl http://localhost:8500/v1/health/service/product-service

# Via service endpoint
curl http://localhost:8080/health
```

### Restart a Service
```bash
docker-compose restart product-service
```

## Stopping the System

```bash
# Stop services (preserves data)
docker-compose down

# Stop and remove all data
docker-compose down -v
```

## Troubleshooting

### Services Not Starting

**Check Docker resources:**
- Ensure Docker has 8GB+ RAM
- Check available disk space

**View logs:**
```bash
docker-compose logs -f
```

### Connection Errors

**Wait longer:**
- Services need 30-60 seconds to fully start
- Check Consul UI for service health

**Check ports:**
```bash
# Windows
netstat -an | findstr "8080 8500"

# Linux/Mac
lsof -i :8080,8500
```

### Build Failures

**Clear cache and rebuild:**
```bash
docker-compose build --no-cache
docker-compose up -d
```

## Next Steps

1. **Read the Documentation**
   - [README.md](README.md) - Full documentation
   - [ARCHITECTURE.md](docs/ARCHITECTURE.md) - System architecture
   - [SCENARIOS.md](docs/SCENARIOS.md) - Practical scenarios
   - [CONFIGURATION.md](docs/CONFIGURATION.md) - Configuration examples

2. **Try the Scenarios**
   - Canary deployment
   - Circuit breaker testing
   - Service authorization
   - Request routing
   - End-to-end tracing

3. **Customize the System**
   - Add your own services
   - Modify traffic rules
   - Create custom dashboards
   - Implement new features

## Getting Help

- Check [README.md](README.md) for detailed documentation
- View logs: `docker-compose logs -f [service-name]`
- Check Consul UI: http://localhost:8500
- Review [SCENARIOS.md](docs/SCENARIOS.md) for examples

## Summary

You now have a fully functional Consul Connect service mesh with:
- ✓ 4 microservices with mTLS encryption
- ✓ Service discovery and health checking
- ✓ Zero-trust security with intentions
- ✓ Traffic management (routing, splitting, failover)
- ✓ Complete observability (metrics, tracing, dashboards)

Explore the features and experiment with different configurations!
