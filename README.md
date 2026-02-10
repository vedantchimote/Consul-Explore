# Consul Connect Service Mesh Demo

A comprehensive, production-ready demonstration of Consul Connect service mesh capabilities using Java Spring Boot microservices. This project showcases real-world service mesh patterns including secure mTLS communication, intelligent traffic management, zero-trust security, and complete observability.

## 🎯 Learning Objectives

This project demonstrates:
- **Service Mesh Architecture**: Complete Consul Connect implementation with Envoy sidecar proxies
- **Secure Communication**: Automatic mTLS encryption with certificate rotation
- **Service Discovery**: Dynamic service registration and health checking
- **Traffic Management**: Intelligent routing, traffic splitting, and automatic failover
- **Zero-Trust Security**: Service-to-service authorization with intentions
- **Observability**: Distributed tracing, metrics collection, and visualization
- **Microservices Patterns**: Inter-service communication, circuit breakers, and resilience
- **Container Orchestration**: Multi-container deployment with Docker Compose

## 📋 Table of Contents

- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Testing the System](#testing-the-system)
- [Service Mesh Features](#service-mesh-features)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)
- [Production-Ready Practices](#production-ready-practices)

## 🏗️ Architecture

The system consists of four microservices orchestrated through Docker Compose:

- **API Gateway** (Port 8080) - Entry point for external requests with distributed tracing
- **Product Service** (Port 8081) - Product catalog management with inventory integration
- **Order Service** (Port 8082) - Order processing with inventory reservation
- **Inventory Service** (Port 8083) - Inventory tracking (leaf service, no dependencies)

All services communicate through Consul Connect with:
- Automatic mTLS encryption
- Service discovery via Consul
- Envoy sidecar proxies for traffic management
- Health checking and automatic failover

**Infrastructure Components:**
- **Consul Server** - Service registry, CA authority, configuration storage
- **Prometheus** - Metrics collection from Envoy proxies
- **Jaeger** - Distributed tracing across all services
- **Grafana** - Metrics and trace visualization

## ✅ Prerequisites

- **Docker Desktop** 4.0+ (with Docker Compose)
- **8GB RAM minimum** (16GB recommended)
- **20GB free disk space**
- **Java 17+** (for local development only)
- **Maven 3.9+** (for local development only)

### Port Requirements

Ensure these ports are available:
- 8080 (API Gateway)
- 8500 (Consul UI)
- 9090 (Prometheus)
- 16686 (Jaeger UI)
- 3000 (Grafana)

## 🚀 Quick Start

### 1. Clone and Start

**Windows:**
```cmd
start.bat
```

**Linux/Mac:**
```bash
chmod +x start.sh
./start.sh
```

### 2. Wait for Services

The system takes 30-60 seconds to fully start. Monitor progress:
```bash
docker-compose logs -f
```

### 3. Verify Services

Check Consul UI to see all services healthy:
```
http://localhost:8500
```

## 🧪 Testing the System

### Basic API Tests

```bash
# Get all products (with stock levels from Inventory Service)
curl http://localhost:8080/products

# Get specific product
curl http://localhost:8080/products/prod-001

# Create an order (reserves inventory)
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-001",
    "items": [
      {"productId": "prod-001", "quantity": 2, "price": 1299.99}
    ]
  }'

# Get order details
curl http://localhost:8080/orders/{order-id}
```

### Test Traffic Routing

```bash
# Route to v2 using header
curl -H "X-Version: v2" http://localhost:8080/products

# Default routing (90% v1, 10% v2)
for i in {1..10}; do curl -s http://localhost:8080/products | grep version; done
```

### Apply Service Mesh Configurations

```bash
# Apply service intentions (zero-trust security)
chmod +x scripts/apply-intentions.sh
./scripts/apply-intentions.sh

# Apply traffic management (routing, splitting, failover)
chmod +x scripts/apply-traffic-config.sh
./scripts/apply-traffic-config.sh
```

## 🎛️ Service Mesh Features

### 1. Service Discovery

All services automatically register with Consul on startup. The service mesh maintains:
- Service catalog with health status
- Dynamic endpoint discovery
- Automatic deregistration on failure

### 2. Secure mTLS Communication

- Consul acts as Certificate Authority
- Automatic certificate issuance and rotation
- All service-to-service traffic encrypted
- Certificate validation on every connection

### 3. Service Intentions (Zero-Trust Security)

Define which services can communicate:
```bash
# View intentions in Consul UI
http://localhost:8500/ui/dc1/intentions
```

Configured intentions:
- api-gateway → product-service (allow)
- api-gateway → order-service (allow)
- product-service → inventory-service (allow)
- order-service → inventory-service (allow)

### 4. Traffic Management

**Service Router**: Header-based routing
- Requests with `X-Version: v2` → product-service-v2
- Default requests → product-service-v1

**Traffic Splitter**: Percentage-based distribution
- 90% traffic → v1
- 10% traffic → v2 (canary deployment)

**Service Resolver**: Load balancing and failover
- Round-robin load balancing
- Automatic failover from v1 to v2
- 5-second connection timeout

### 5. Observability

**Metrics (Prometheus)**:
```
http://localhost:9090
```
- Request rate, latency, error rate
- Connection counts and health
- Envoy proxy metrics

**Distributed Tracing (Jaeger)**:
```
http://localhost:16686
```
- End-to-end request traces
- Service dependency visualization
- Performance bottleneck identification

**Visualization (Grafana)**:
```
http://localhost:3000
Username: admin
Password: admin
```
- Pre-configured service mesh dashboard
- Real-time metrics visualization
- Custom dashboard creation

## 📁 Project Structure

```
.
├── services/
│   ├── api-gateway/          # API Gateway with Jaeger tracing
│   ├── product-service/      # Product catalog service
│   ├── order-service/        # Order management service
│   └── inventory-service/    # Inventory tracking service
├── config/
│   ├── consul/              # Service registrations and intentions
│   │   ├── intentions/      # Service intention policies
│   │   └── traffic/         # Traffic management configs
│   ├── prometheus/          # Prometheus scrape configs
│   └── grafana/            # Grafana datasources and dashboards
├── scripts/
│   ├── apply-intentions.sh  # Apply service intentions
│   ├── apply-traffic-config.sh  # Apply traffic management
│   └── test-api.sh         # API test suite
├── docker-compose.yml       # Service orchestration
├── start.sh / start.bat    # Startup scripts
└── README.md               # This file
```

## ⚙️ Configuration

### Service Registration

Each service registers with Consul using JSON configuration:
```json
{
  "service": {
    "name": "product-service",
    "port": 8081,
    "connect": {
      "sidecar_service": {
        "proxy": {
          "upstreams": [
            {
              "destination_name": "inventory-service",
              "local_bind_port": 9003
            }
          ]
        }
      }
    }
  }
}
```

### Health Checks

All services implement health endpoints:
- HTTP health checks every 10 seconds
- 2-second timeout
- Automatic deregistration after 30 seconds critical

## 🔧 Troubleshooting

### Services Not Starting

**Issue**: Containers fail to start or crash
**Solutions**:
- Ensure Docker has 8GB+ RAM allocated
- Check port availability: `netstat -an | findstr "8080 8500"`
- View logs: `docker-compose logs -f [service-name]`
- Rebuild: `docker-compose build --no-cache`

### Connection Refused Errors

**Issue**: API returns connection errors
**Solutions**:
- Wait 60 seconds for full startup
- Check service health in Consul UI: http://localhost:8500
- Verify all services are registered
- Check sidecar proxy logs: `docker-compose logs inventory-sidecar`

### Service Intentions Blocking Traffic

**Issue**: Services can't communicate after applying intentions
**Solutions**:
- Verify intentions in Consul UI
- Check intention order (specific before wildcard)
- Reapply intentions: `./scripts/apply-intentions.sh`

### Build Failures

**Issue**: Maven build fails in Docker
**Solutions**:
- Ensure internet connectivity for dependencies
- Clear Maven cache: `docker-compose build --no-cache`
- Check Java version in Dockerfile (requires Java 17)

### Viewing Logs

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

## 🏆 Production-Ready Practices

This project demonstrates:

1. **Security**
   - mTLS encryption for all service communication
   - Zero-trust security with service intentions
   - Certificate rotation and validation

2. **Resilience**
   - Health checking and automatic failover
   - Circuit breaker patterns
   - Retry logic and timeouts

3. **Observability**
   - Distributed tracing for request flows
   - Metrics collection and alerting
   - Centralized logging

4. **Traffic Management**
   - Canary deployments with traffic splitting
   - Header-based routing for A/B testing
   - Load balancing across instances

5. **Operational Excellence**
   - Infrastructure as code (Docker Compose)
   - Automated service registration
   - Health-based routing decisions

## 🛑 Stopping the Services

```bash
# Stop services (preserves data)
docker-compose down

# Stop and remove all data
docker-compose down -v

# Stop specific service
docker-compose stop product-service
```

## 📚 Documentation

### Interactive Documentation Site

This project includes a comprehensive Docsify documentation website with:
- Full-text search
- Interactive Mermaid diagrams
- Code syntax highlighting
- Tabbed content
- Alert boxes

**View the documentation:**

```bash
# Windows
serve-docs.bat

# Linux/Mac
chmod +x serve-docs.sh
./serve-docs.sh
```

Then open: http://localhost:3000

### Documentation Sections

- **[Quick Start](QUICKSTART.md)** - Get running in 5 minutes
- **[Architecture](docs/ARCHITECTURE.md)** - System design and diagrams
- **[Configuration](docs/CONFIGURATION.md)** - Configuration examples
- **[Scenarios](docs/SCENARIOS.md)** - Practical tutorials
- **[Monitoring](docs/MONITORING.md)** - Observability setup
- **[Troubleshooting](docs/troubleshooting.md)** - Common issues
- **[Glossary](docs/glossary.md)** - Service mesh terminology
- **[FAQ](docs/faq.md)** - Frequently asked questions

See **[DOCUMENTATION.md](DOCUMENTATION.md)** for the complete documentation guide.

## 📚 Additional Resources

- [Consul Connect Documentation](https://www.consul.io/docs/connect)
- [Envoy Proxy Documentation](https://www.envoyproxy.io/docs)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Prometheus Documentation](https://prometheus.io/docs)
- [Jaeger Documentation](https://www.jaegertracing.io/docs)

## 📄 License

MIT License - Free to use for learning and portfolio purposes.

## 🤝 Contributing

This is a learning/demonstration project. Feel free to fork and customize for your needs!

---

**Built with**: Java 17, Spring Boot 3.2, Consul 1.17, Docker Compose, Envoy, Prometheus, Jaeger, Grafana
