# Consul Connect Service Mesh Documentation

Welcome to the comprehensive documentation for the Consul Connect Service Mesh demonstration project!

## 🎯 What is This Project?

This is a production-ready demonstration of **Consul Connect service mesh** capabilities using Java Spring Boot microservices. It showcases real-world patterns for building secure, observable, and resilient distributed systems.

## ✨ Key Features

<div class="feature-grid">
  <div class="feature-card">
    <h3>🏗️ Microservices Architecture</h3>
    <p>Four interconnected services demonstrating realistic service mesh patterns</p>
  </div>
  
  <div class="feature-card">
    <h3>🔒 Secure by Default</h3>
    <p>Automatic mTLS encryption with certificate rotation and zero-trust security</p>
  </div>
  
  <div class="feature-card">
    <h3>🚦 Traffic Management</h3>
    <p>Intelligent routing, traffic splitting, and automatic failover</p>
  </div>
  
  <div class="feature-card">
    <h3>📊 Full Observability</h3>
    <p>Metrics, distributed tracing, and visualization with Prometheus, Jaeger, and Grafana</p>
  </div>
  
  <div class="feature-card">
    <h3>🐳 Easy Deployment</h3>
    <p>Complete Docker Compose setup with automated scripts</p>
  </div>
  
  <div class="feature-card">
    <h3>📚 Comprehensive Docs</h3>
    <p>Detailed guides, scenarios, and best practices</p>
  </div>
</div>

## 🚀 Quick Navigation

### For Beginners
- **[Quick Start Guide](quickstart.md)** - Get running in 5 minutes
- **[Prerequisites](prerequisites.md)** - What you need to install
- **[First Steps](first-steps.md)** - Your first API calls

### For Developers
- **[Architecture Overview](architecture.md)** - System design and components
- **[Service Documentation](services-api-gateway.md)** - Detailed service specs
- **[Configuration Guide](configuration.md)** - How to configure the mesh

### For Operators
- **[Deployment Guide](operations-deployment.md)** - Production deployment
- **[Monitoring Setup](monitoring.md)** - Metrics and alerting
- **[Troubleshooting](troubleshooting.md)** - Common issues and solutions

### For Learners
- **[Practical Scenarios](scenarios.md)** - Step-by-step tutorials
- **[Best Practices](best-practices.md)** - Production-ready patterns
- **[Glossary](glossary.md)** - Service mesh terminology

## 🏗️ System Architecture

```mermaid
graph TB
    subgraph "External"
        Client[Client/Browser]
    end
    
    subgraph "Service Mesh"
        subgraph "API Gateway"
            API[API Gateway<br/>:8080]
            API_Proxy[Envoy Proxy]
        end
        
        subgraph "Product Service"
            Product[Product Service<br/>:8081]
            Product_Proxy[Envoy Proxy]
        end
        
        subgraph "Order Service"
            Order[Order Service<br/>:8082]
            Order_Proxy[Envoy Proxy]
        end
        
        subgraph "Inventory Service"
            Inventory[Inventory Service<br/>:8083]
            Inventory_Proxy[Envoy Proxy]
        end
        
        Consul[Consul Server<br/>Service Registry]
    end
    
    subgraph "Observability"
        Prometheus[Prometheus]
        Jaeger[Jaeger]
        Grafana[Grafana]
    end
    
    Client -->|HTTP| API
    API --> API_Proxy
    API_Proxy -->|mTLS| Product_Proxy
    API_Proxy -->|mTLS| Order_Proxy
    Product_Proxy --> Product
    Order_Proxy --> Order
    Product_Proxy -->|mTLS| Inventory_Proxy
    Order_Proxy -->|mTLS| Inventory_Proxy
    Inventory_Proxy --> Inventory
    
    API_Proxy -.->|Register| Consul
    Product_Proxy -.->|Register| Consul
    Order_Proxy -.->|Register| Consul
    Inventory_Proxy -.->|Register| Consul
    
    API_Proxy -.->|Metrics| Prometheus
    Product_Proxy -.->|Metrics| Prometheus
    Order_Proxy -.->|Metrics| Prometheus
    Inventory_Proxy -.->|Metrics| Prometheus
    
    API_Proxy -.->|Traces| Jaeger
    Product_Proxy -.->|Traces| Jaeger
    Order_Proxy -.->|Traces| Jaeger
    Inventory_Proxy -.->|Traces| Jaeger
    
    Prometheus --> Grafana
    Jaeger --> Grafana
    
    style Client fill:#e1f5ff
    style Consul fill:#ffd6e0
    style Prometheus fill:#fff4e6
    style Jaeger fill:#e8f5e9
    style Grafana fill:#f3e5f5
```

## 📊 What You'll Learn

This project demonstrates:

1. **Service Mesh Fundamentals**
   - Service discovery and registration
   - Sidecar proxy pattern
   - Control plane vs data plane

2. **Security**
   - Automatic mTLS encryption
   - Certificate management
   - Zero-trust with service intentions
   - Authorization policies

3. **Traffic Management**
   - Intelligent routing
   - Canary deployments
   - Traffic splitting
   - Automatic failover
   - Load balancing

4. **Observability**
   - Metrics collection
   - Distributed tracing
   - Log aggregation
   - Dashboard creation
   - Alerting

5. **Resilience**
   - Health checking
   - Circuit breakers
   - Retry logic
   - Timeout configuration

## 🎓 Learning Path

```mermaid
graph LR
    A[Quick Start] --> B[Architecture]
    B --> C[Services]
    C --> D[Service Mesh Features]
    D --> E[Traffic Management]
    E --> F[Observability]
    F --> G[Scenarios]
    G --> H[Best Practices]
    
    style A fill:#42b983
    style H fill:#42b983
```

### Beginner Path
1. [Quick Start](quickstart.md) - Get it running
2. [Architecture Overview](architecture.md) - Understand the system
3. [First Steps](first-steps.md) - Make your first API calls
4. [Service Discovery](features-discovery.md) - Learn how services find each other

### Intermediate Path
5. [Service Intentions](features-intentions.md) - Implement security
6. [Traffic Management](features-traffic.md) - Control request flow
7. [Canary Deployment](scenario-canary.md) - Deploy safely
8. [Monitoring Setup](monitoring.md) - Observe your system

### Advanced Path
9. [Circuit Breaker](scenario-circuit-breaker.md) - Handle failures
10. [Performance Tuning](operations-performance.md) - Optimize
11. [Best Practices](best-practices.md) - Production patterns
12. [Troubleshooting](troubleshooting.md) - Debug issues

## 🔧 Technology Stack

| Component | Technology | Purpose |
|-----------|-----------|---------|
| **Services** | Java 17, Spring Boot 3.2 | Microservices implementation |
| **Service Mesh** | Consul 1.17, Envoy | Service discovery, mTLS, traffic management |
| **Metrics** | Prometheus | Metrics collection and alerting |
| **Tracing** | Jaeger | Distributed tracing |
| **Visualization** | Grafana | Dashboards and monitoring |
| **Orchestration** | Docker Compose | Container management |

## 📦 Project Structure

```
consul-connect-mesh/
├── services/              # Microservices
│   ├── api-gateway/      # Entry point
│   ├── product-service/  # Product catalog
│   ├── order-service/    # Order processing
│   └── inventory-service/# Inventory tracking
├── config/               # Configuration files
│   ├── consul/          # Service registrations
│   ├── prometheus/      # Metrics config
│   └── grafana/         # Dashboards
├── scripts/             # Automation scripts
├── docs/                # This documentation
└── docker-compose.yml   # Orchestration
```

## 🎯 Use Cases

This project is perfect for:

- **Learning** service mesh concepts
- **Portfolio** demonstration
- **Teaching** microservices patterns
- **Prototyping** distributed systems
- **Understanding** Consul Connect
- **Experimenting** with traffic management

## 🤝 Contributing

This is a learning/demonstration project. Feel free to:
- Fork and customize
- Report issues
- Suggest improvements
- Share your experience

## 📄 License

MIT License - Free to use for learning and portfolio purposes.

## 🚀 Ready to Start?

Choose your path:

- **Quick Start**: [Get running in 5 minutes →](quickstart.md)
- **Deep Dive**: [Understand the architecture →](architecture.md)
- **Hands-On**: [Try practical scenarios →](scenarios.md)

---

> **Note**: This documentation is comprehensive and searchable. Use the search bar above to find specific topics quickly!
