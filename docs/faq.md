# Frequently Asked Questions

Common questions about the Consul Connect Service Mesh project.

## General Questions

### What is this project?

This is a comprehensive demonstration of Consul Connect service mesh capabilities using Java Spring Boot microservices. It's designed for learning, portfolio demonstration, and understanding production-ready service mesh patterns.

### Who is this project for?

- **Developers** learning microservices and service mesh
- **Students** studying distributed systems
- **Job seekers** building portfolio projects
- **Engineers** evaluating Consul Connect
- **Teachers** demonstrating service mesh concepts

### Is this production-ready?

The patterns and practices demonstrated are production-ready, but this specific implementation is optimized for learning and demonstration. For production use, you would need to add:
- Persistent data storage
- Authentication/authorization
- Monitoring alerts
- Backup and recovery
- Security hardening

### Can I use this in my portfolio?

Absolutely! This project is MIT licensed and designed to showcase your understanding of:
- Microservices architecture
- Service mesh concepts
- Distributed systems
- DevOps practices
- Modern cloud-native patterns

## Technical Questions

### Why Java and Spring Boot?

Java and Spring Boot were chosen because:
- Widely used in enterprise
- Excellent for demonstrating patterns
- Strong ecosystem
- Good for portfolios
- Easy to understand

However, the service mesh concepts apply to any language!

### Why Consul Connect instead of Istio?

Consul Connect was chosen for:
- **Simplicity**: Easier to learn and understand
- **Flexibility**: Works with or without Kubernetes
- **Focus**: Core service mesh features without overwhelming complexity
- **Documentation**: Excellent learning resources

Both are excellent choices for production!

### Can I run this without Docker?

Yes, but it's more complex. You would need to:
1. Install and run Consul locally
2. Build each service with Maven
3. Run each service with proper configuration
4. Set up Envoy proxies manually
5. Configure networking

Docker Compose simplifies this significantly!

### How much does it cost to run?

**Zero!** Everything runs locally on your machine. No cloud costs, no subscriptions. You only need:
- Your computer
- Docker Desktop (free)
- Internet for initial downloads

## Setup and Installation

### Why is the first start so slow?

The first start takes 5-10 minutes because Docker needs to:
- Download base images (Java, Consul, Prometheus, etc.)
- Build service images
- Compile Java code
- Initialize databases

Subsequent starts are much faster (30-60 seconds)!

### Can I run this on Windows?

Yes! The project fully supports Windows with:
- Batch scripts (.bat files)
- Windows-compatible commands
- WSL2 support for Docker

### What if I don't have 8GB RAM?

You can try with less, but:
- Services may crash
- Performance will suffer
- Some features may not work

Consider:
- Closing other applications
- Running fewer services
- Increasing Docker's memory allocation

### Can I run individual services?

Yes! Each service can run independently:

```bash
cd services/inventory-service
mvn clean package
java -jar target/*.jar
```

However, you'll need to:
- Run Consul separately
- Configure service registration
- Set up networking

## Usage Questions

### How do I test the API?

Use cURL, Postman, or any HTTP client:

```bash
# Get products
curl http://localhost:8080/products

# Create order
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"cust-001","items":[...]}'
```

See [First Steps](first-steps.md) for more examples.

### Where can I see the services?

Access points:
- **Consul UI**: http://localhost:8500 - Service registry
- **API Gateway**: http://localhost:8080 - API endpoints
- **Prometheus**: http://localhost:9090 - Metrics
- **Jaeger**: http://localhost:16686 - Traces
- **Grafana**: http://localhost:3000 - Dashboards

### How do I view logs?

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f product-service

# Last 100 lines
docker-compose logs --tail=100 api-gateway
```

### How do I restart a service?

```bash
# Restart one service
docker-compose restart product-service

# Restart all services
docker-compose restart

# Stop and start (full restart)
docker-compose down
docker-compose up -d
```

## Service Mesh Questions

### What is a service mesh?

A service mesh is a dedicated infrastructure layer for managing service-to-service communication. It provides:
- Service discovery
- Load balancing
- Encryption (mTLS)
- Observability
- Traffic management

See [Architecture](architecture.md) for details.

### What is mTLS?

Mutual TLS (mTLS) is a security protocol where:
- Both client and server authenticate each other
- Communication is encrypted
- Certificates verify identity

In Consul Connect, mTLS is automatic!

### What are service intentions?

Service intentions are authorization policies that define which services can communicate. They implement zero-trust security where:
- No service trusts any other by default
- Communication must be explicitly allowed
- Policies are enforced by proxies

### How does service discovery work?

1. Service starts and registers with Consul
2. Consul assigns a certificate
3. Other services query Consul for endpoints
4. Consul returns healthy instances
5. Services connect via mTLS

All automatic!

### What is a sidecar proxy?

A sidecar proxy runs alongside each service and:
- Handles all network communication
- Enforces security policies
- Collects metrics
- Manages connections

The application code stays simple!

## Troubleshooting

### Services won't start

**Check:**
1. Docker is running: `docker info`
2. Ports are available: `netstat -an | findstr "8080 8500"`
3. Sufficient resources: Docker has 8GB+ RAM
4. Logs: `docker-compose logs -f`

See [Troubleshooting](troubleshooting.md) for more.

### Connection refused errors

**Wait longer!** Services need 30-60 seconds to:
- Start applications
- Register with Consul
- Establish connections
- Pass health checks

Check Consul UI for service health.

### Port already in use

**Find and stop the conflicting process:**

Windows:
```cmd
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

Linux/Mac:
```bash
lsof -ti:8080
kill -9 <PID>
```

### Build failures

**Try:**
1. Clear Docker cache: `docker-compose build --no-cache`
2. Check internet connection (Maven needs to download dependencies)
3. Ensure sufficient disk space
4. Check logs: `docker-compose logs -f`

### Services are slow

**Possible causes:**
- Insufficient RAM (need 8GB+)
- Too many other applications running
- Docker resource limits too low
- Disk I/O bottleneck

**Solutions:**
- Close other applications
- Increase Docker resources
- Use SSD instead of HDD

## Learning Questions

### Where should I start?

Follow this path:
1. [Quick Start](quickstart.md) - Get it running
2. [Architecture](architecture.md) - Understand the design
3. [First Steps](first-steps.md) - Make API calls
4. [Scenarios](scenarios.md) - Try hands-on tutorials

### What should I learn first?

Focus on:
1. **Service mesh basics** - What and why
2. **Service discovery** - How services find each other
3. **mTLS** - Secure communication
4. **Traffic management** - Routing and splitting
5. **Observability** - Metrics and tracing

### How long does it take to learn?

Depends on your background:
- **Beginners**: 2-3 days for basics
- **Intermediate**: 1 day for core concepts
- **Advanced**: Few hours to explore features

### What are the key concepts?

Must-know concepts:
1. Microservices architecture
2. Service mesh pattern
3. Sidecar proxy pattern
4. Service discovery
5. mTLS encryption
6. Zero-trust security
7. Traffic management
8. Observability (metrics, traces, logs)

### Where can I learn more?

Resources:
- [Consul Documentation](https://www.consul.io/docs)
- [Envoy Documentation](https://www.envoyproxy.io/docs)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Microservices Patterns](https://microservices.io/patterns)

## Customization Questions

### Can I add my own service?

Yes! Follow the pattern:
1. Create Spring Boot service
2. Add Dockerfile
3. Create Consul registration JSON
4. Add to docker-compose.yml
5. Configure sidecar proxy

See existing services as examples.

### Can I use a different language?

Absolutely! The service mesh works with any language. You could use:
- Python (Flask, FastAPI)
- Node.js (Express)
- Go
- .NET Core
- Ruby

The Envoy proxy handles communication!

### Can I add authentication?

Yes! You could add:
- JWT tokens
- OAuth2
- API keys
- Basic auth

Implement in API Gateway for centralized auth.

### Can I use a real database?

Yes! Replace in-memory storage with:
- PostgreSQL
- MySQL
- MongoDB
- Redis

Add database containers to docker-compose.yml.

### Can I deploy to Kubernetes?

Yes! The concepts translate directly. You would:
1. Create Kubernetes manifests
2. Use Consul on Kubernetes
3. Configure service mesh
4. Deploy services

## Performance Questions

### How many requests can it handle?

This demo is not optimized for performance, but can handle:
- **Development**: 10-100 req/s
- **Testing**: 100-1000 req/s

For production scale, you would need:
- Multiple instances
- Load balancing
- Caching
- Database optimization

### Can it scale?

Yes! Services are stateless and can scale horizontally:

```bash
# Scale product service to 3 instances
docker-compose up -d --scale product-service=3
```

Consul automatically discovers new instances!

### What are the resource requirements?

Minimum per service:
- **CPU**: 0.25 cores
- **Memory**: 256MB
- **Disk**: 100MB

Total for all services:
- **CPU**: 2+ cores
- **Memory**: 8GB
- **Disk**: 10GB

## Contributing Questions

### Can I contribute?

Yes! Contributions welcome:
- Bug reports
- Feature suggestions
- Documentation improvements
- Code contributions

### How do I report issues?

1. Check existing issues
2. Provide details:
   - What you did
   - What happened
   - What you expected
   - Logs and errors
3. Include environment info

### Can I fork this project?

Absolutely! This project is MIT licensed. You can:
- Fork and modify
- Use in your portfolio
- Build upon it
- Share with others

Just maintain the license!

## Still Have Questions?

- Check the [Troubleshooting Guide](troubleshooting.md)
- Read the [Architecture Documentation](architecture.md)
- Try the [Practical Scenarios](scenarios.md)
- Open an issue on GitHub

---

> [!TIP]
> Can't find your question? Use the search function (top right) to search all documentation!
