# Quick Start Guide

Get the Consul Connect Service Mesh running in 5 minutes!

## Prerequisites Check

Before starting, ensure you have:

- ✅ Docker Desktop installed and running
- ✅ 8GB RAM available
- ✅ 10GB free disk space
- ✅ Ports 8080, 8500, 9090, 16686, 3000 available

> [!TIP]
> Need help with prerequisites? See the [detailed prerequisites guide](prerequisites.md).

## Step 1: Start the System

<!-- tabs:start -->

#### **Windows**

```cmd
setup.bat
```

#### **Linux/Mac**

```bash
chmod +x setup.sh
./setup.sh
```

<!-- tabs:end -->

The setup script will:
1. ✓ Check prerequisites
2. ✓ Build Docker images
3. ✓ Start all services
4. ✓ Verify health

**Expected output:**
```
==========================================
Setup Complete!
==========================================

Access Points:
  • Consul UI:        http://localhost:8500
  • API Gateway:      http://localhost:8080
  • Prometheus:       http://localhost:9090
  • Jaeger UI:        http://localhost:16686
  • Grafana:          http://localhost:3000
```

> [!NOTE]
> First-time setup takes 5-10 minutes to download and build images. Subsequent starts are much faster!

## Step 2: Verify Services

### Check Consul UI

Open your browser to:
```
http://localhost:8500
```

You should see all services with green checkmarks:

```mermaid
graph LR
    A[Consul UI] --> B[✓ api-gateway]
    A --> C[✓ product-service]
    A --> D[✓ order-service]
    A --> E[✓ inventory-service]
    
    style B fill:#d4edda
    style C fill:#d4edda
    style D fill:#d4edda
    style E fill:#d4edda
```

### Quick Health Check

```bash
# Check API Gateway
curl http://localhost:8080/health

# Expected response:
# {"status":"UP","service":"api-gateway"}
```

## Step 3: Test the API

### Get All Products

```bash
curl http://localhost:8080/products
```

**Expected response:**
```json
[
  {
    "id": "prod-001",
    "name": "Laptop Pro",
    "description": "High-performance laptop",
    "price": 1299.99,
    "category": "Electronics",
    "stockLevel": 100
  },
  ...
]
```

### Get Specific Product

```bash
curl http://localhost:8080/products/prod-001
```

### Create an Order

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-001",
    "items": [
      {"productId": "prod-001", "quantity": 2, "price": 1299.99}
    ]
  }'
```

**Expected response:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "cust-001",
  "items": [...],
  "status": "PENDING",
  "totalAmount": 2599.98,
  "createdAt": "2024-01-15T10:30:00"
}
```

## Step 4: Apply Service Mesh Features

### Enable Zero-Trust Security

<!-- tabs:start -->

#### **Windows**

```cmd
scripts\apply-intentions.bat
```

#### **Linux/Mac**

```bash
chmod +x scripts/apply-intentions.sh
./scripts/apply-intentions.sh
```

<!-- tabs:end -->

This configures service-to-service authorization:

```mermaid
graph LR
    A[api-gateway] -->|ALLOW| B[product-service]
    A -->|ALLOW| C[order-service]
    B -->|ALLOW| D[inventory-service]
    C -->|ALLOW| D
    
    style A fill:#42b983
    style B fill:#42b983
    style C fill:#42b983
    style D fill:#42b983
```

### Enable Traffic Management

<!-- tabs:start -->

#### **Windows**

```cmd
scripts\apply-traffic-config.bat
```

#### **Linux/Mac**

```bash
chmod +x scripts/apply-traffic-config.sh
./scripts/apply-traffic-config.sh
```

<!-- tabs:end -->

This enables:
- ✓ Header-based routing
- ✓ Traffic splitting (90% v1, 10% v2)
- ✓ Automatic failover

## Step 5: Explore Observability

### Metrics with Prometheus

Open: http://localhost:9090

Try this query to see request rates:
```promql
rate(envoy_http_downstream_rq_total[5m])
```

### Distributed Tracing with Jaeger

Open: http://localhost:16686

1. Select service: `api-gateway`
2. Click "Find Traces"
3. Click on a trace to see the full request flow

**Example trace visualization:**

```mermaid
gantt
    title Request Trace Timeline
    dateFormat X
    axisFormat %L ms
    
    section API Gateway
    Request received: 0, 50
    
    section Order Service
    Process order: 5, 40
    
    section Inventory Service
    Reserve stock: 10, 15
```

### Dashboards with Grafana

Open: http://localhost:3000
- Username: `admin`
- Password: `admin`

Navigate to "Service Mesh Overview" dashboard to see:
- Request rates
- Error rates
- Latency percentiles
- Active connections

## Step 6: Test Advanced Features

### Test Traffic Routing

Route to v2 using a header:

```bash
curl -H "X-Version: v2" http://localhost:8080/products
```

Test traffic distribution:

```bash
# Make 10 requests and observe version distribution
for i in {1..10}; do 
  curl -s http://localhost:8080/products | head -1
done
```

Expected: ~9 requests to v1, ~1 request to v2

### Test Automatic Failover

```bash
# Stop product-service v1
docker-compose stop product-service

# Requests automatically failover to v2
curl http://localhost:8080/products

# Restart v1
docker-compose start product-service
```

> [!TIP]
> Watch the Consul UI during failover to see health status changes in real-time!

## Common Commands

### View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f product-service

# Sidecar proxy
docker-compose logs -f product-sidecar

# Last 100 lines
docker-compose logs --tail=100 api-gateway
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

### Stop the System

```bash
# Stop services (preserves data)
docker-compose down

# Stop and remove all data
docker-compose down -v
```

## Troubleshooting

### Services Not Starting

**Check Docker resources:**
```bash
docker info
```

Ensure Docker has:
- 8GB+ RAM allocated
- Sufficient disk space

**View logs:**
```bash
docker-compose logs -f
```

### Connection Errors

**Wait longer:**
Services need 30-60 seconds to fully start.

**Check service health:**
```bash
curl http://localhost:8500/v1/health/state/any
```

### Port Conflicts

**Check if ports are in use:**

<!-- tabs:start -->

#### **Windows**

```cmd
netstat -an | findstr "8080 8500 9090"
```

#### **Linux/Mac**

```bash
lsof -i :8080,8500,9090,16686,3000
```

<!-- tabs:end -->

### Build Failures

**Clear cache and rebuild:**
```bash
docker-compose build --no-cache
docker-compose up -d
```

> [!NOTE]
> For more troubleshooting help, see the [detailed troubleshooting guide](troubleshooting.md).

## Next Steps

Now that you have the system running, explore:

1. **[Architecture Overview](architecture.md)** - Understand how it works
2. **[Practical Scenarios](scenarios.md)** - Try hands-on tutorials
3. **[Configuration Guide](configuration.md)** - Customize the mesh
4. **[Monitoring Setup](monitoring.md)** - Set up alerts

## Quick Reference

### Access Points

| Service | URL | Credentials |
|---------|-----|-------------|
| Consul UI | http://localhost:8500 | None |
| API Gateway | http://localhost:8080 | None |
| Prometheus | http://localhost:9090 | None |
| Jaeger | http://localhost:16686 | None |
| Grafana | http://localhost:3000 | admin/admin |

### Service Ports

| Service | Application | Sidecar | Metrics |
|---------|------------|---------|---------|
| Inventory | 8083 | 21000 | 9102 |
| Product | 8081 | 21001 | 9103 |
| Order | 8082 | 21002 | 9104 |
| API Gateway | 8080 | 21003 | 9105 |

### Useful Commands

```bash
# Start system
./setup.sh

# Stop system
docker-compose down

# View all logs
docker-compose logs -f

# Restart service
docker-compose restart <service-name>

# Check health
curl http://localhost:8500/v1/health/state/any

# Apply intentions
./scripts/apply-intentions.sh

# Apply traffic config
./scripts/apply-traffic-config.sh
```

---

**Congratulations!** 🎉 You now have a fully functional Consul Connect service mesh running. Explore the documentation to learn more about each feature!
