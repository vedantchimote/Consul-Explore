# Architecture Documentation

## System Overview

This document provides detailed architecture diagrams and explanations for the Consul Connect Service Mesh demonstration project.

## Overall System Architecture

```mermaid
graph TB
    subgraph "External"
        Client[Client/Browser]
    end
    
    subgraph "Service Mesh Infrastructure"
        Consul[Consul Server<br/>Service Registry<br/>CA Authority]
        Prometheus[Prometheus<br/>Metrics Collector]
        Jaeger[Jaeger<br/>Distributed Tracing]
        Grafana[Grafana<br/>Visualization]
    end
    
    subgraph "API Gateway Service"
        API[API Gateway<br/>:8080]
        API_Proxy[Envoy Sidecar]
    end
    
    subgraph "Product Service"
        Product[Product Service<br/>:8081]
        Product_Proxy[Envoy Sidecar]
    end
    
    subgraph "Product Service v2"
        Product_v2[Product Service v2<br/>:8081]
        Product_v2_Proxy[Envoy Sidecar]
    end
    
    subgraph "Order Service"
        Order[Order Service<br/>:8082]
        Order_Proxy[Envoy Sidecar]
    end
    
    subgraph "Inventory Service"
        Inventory[Inventory Service<br/>:8083]
        Inventory_Proxy[Envoy Sidecar]
    end
    
    Client -->|HTTP| API
    API -->|localhost:9001| API_Proxy
    API -->|localhost:9002| API_Proxy
    
    API_Proxy -->|mTLS| Product_Proxy
    API_Proxy -->|mTLS| Product_v2_Proxy
    API_Proxy -->|mTLS| Order_Proxy
    
    Product_Proxy -->|localhost:8081| Product
    Product_v2_Proxy -->|localhost:8081| Product_v2
    Order_Proxy -->|localhost:8082| Order
    
    Product_Proxy -->|mTLS| Inventory_Proxy
    Order_Proxy -->|mTLS| Inventory_Proxy
    Inventory_Proxy -->|localhost:8083| Inventory
    
    API_Proxy -.->|Register/Discover| Consul
    Product_Proxy -.->|Register/Discover| Consul
    Product_v2_Proxy -.->|Register/Discover| Consul
    Order_Proxy -.->|Register/Discover| Consul
    Inventory_Proxy -.->|Register/Discover| Consul
    
    API_Proxy -.->|Metrics| Prometheus
    Product_Proxy -.->|Metrics| Prometheus
    Product_v2_Proxy -.->|Metrics| Prometheus
    Order_Proxy -.->|Metrics| Prometheus
    Inventory_Proxy -.->|Metrics| Prometheus
    
    API_Proxy -.->|Traces| Jaeger
    Product_Proxy -.->|Traces| Jaeger
    Product_v2_Proxy -.->|Traces| Jaeger
    Order_Proxy -.->|Traces| Jaeger
    Inventory_Proxy -.->|Traces| Jaeger
    
    Prometheus -->|Query| Grafana
    Jaeger -->|Query| Grafana
```

## Service Communication Flow

```mermaid
sequenceDiagram
    participant Client
    participant API as API Gateway
    participant API_Proxy as API Envoy
    participant Consul
    participant Product_Proxy as Product Envoy
    participant Product as Product Service
    participant Inventory_Proxy as Inventory Envoy
    participant Inventory as Inventory Service
    
    Client->>API: GET /products
    API->>API_Proxy: Forward to Product Service
    
    API_Proxy->>Consul: Discover Product Service
    Consul-->>API_Proxy: Healthy instances
    
    API_Proxy->>API_Proxy: Check Service Intention
    Note over API_Proxy: api-gateway → product-service: ALLOW
    
    API_Proxy->>Product_Proxy: mTLS Request
    Product_Proxy->>Product_Proxy: Verify Certificate
    Product_Proxy->>Product: localhost:8081
    
    Product->>Product_Proxy: Query Inventory
    Product_Proxy->>Consul: Discover Inventory Service
    Consul-->>Product_Proxy: Healthy instances
    
    Product_Proxy->>Product_Proxy: Check Service Intention
    Note over Product_Proxy: product-service → inventory-service: ALLOW
    
    Product_Proxy->>Inventory_Proxy: mTLS Request
    Inventory_Proxy->>Inventory_Proxy: Verify Certificate
    Inventory_Proxy->>Inventory: localhost:8083
    
    Inventory-->>Inventory_Proxy: Stock levels
    Inventory_Proxy-->>Product_Proxy: mTLS Response
    Product_Proxy-->>Product: Response
    
    Product-->>Product_Proxy: Products with stock
    Product_Proxy-->>API_Proxy: mTLS Response
    API_Proxy-->>API: Response
    API-->>Client: JSON Response
    
    Note over API_Proxy,Inventory_Proxy: All communication encrypted with mTLS
    Note over API_Proxy,Consul: Service intentions enforced at each hop
```

## Security Policy Enforcement

```mermaid
graph TD
    subgraph "Service Intentions (Zero-Trust)"
        Default[Default: DENY ALL]
        
        Intent1[api-gateway → product-service<br/>Action: ALLOW]
        Intent2[api-gateway → order-service<br/>Action: ALLOW]
        Intent3[product-service → inventory-service<br/>Action: ALLOW]
        Intent4[order-service → inventory-service<br/>Action: ALLOW]
    end
    
    subgraph "Enforcement Points"
        Product_Proxy[Product Envoy Proxy]
        Order_Proxy[Order Envoy Proxy]
        Inventory_Proxy[Inventory Envoy Proxy]
    end
    
    Intent1 -->|Enforced by| Product_Proxy
    Intent2 -->|Enforced by| Order_Proxy
    Intent3 -->|Enforced by| Inventory_Proxy
    Intent4 -->|Enforced by| Inventory_Proxy
    
    Default -.->|Fallback| Product_Proxy
    Default -.->|Fallback| Order_Proxy
    Default -.->|Fallback| Inventory_Proxy
    
    Product_Proxy -->|403 if denied| API_Gateway
    Order_Proxy -->|403 if denied| API_Gateway
    Inventory_Proxy -->|403 if denied| Product_Service
    Inventory_Proxy -->|403 if denied| Order_Service
```

## Traffic Management Flow

```mermaid
graph LR
    subgraph "Client Request"
        Request[HTTP Request<br/>Header: X-Version]
    end
    
    subgraph "Service Router"
        Router{Service Router<br/>product-service}
        Router -->|X-Version: v2| Route_v2[Route to v2]
        Router -->|Default| Route_v1[Route to v1]
    end
    
    subgraph "Traffic Splitter"
        Splitter{Traffic Splitter<br/>90/10 split}
        Splitter -->|90%| Split_v1[v1 Subset]
        Splitter -->|10%| Split_v2[v2 Subset]
    end
    
    subgraph "Service Resolver"
        Resolver[Service Resolver<br/>Load Balancer]
        Resolver -->|Round Robin| Instance1[product-service-1<br/>v1]
        Resolver -->|Failover| Instance2[product-service-v2<br/>v2]
    end
    
    Request --> Router
    Route_v1 --> Splitter
    Route_v2 --> Split_v2
    
    Split_v1 --> Resolver
    Split_v2 --> Resolver
    
    Resolver --> Instance1
    Resolver --> Instance2
```

## Data Flow - Order Creation

```mermaid
sequenceDiagram
    participant Client
    participant API as API Gateway
    participant Order as Order Service
    participant Inventory as Inventory Service
    
    Client->>API: POST /orders
    Note over Client,API: Order with items
    
    API->>Order: Create Order
    
    loop For each item
        Order->>Inventory: Reserve Stock
        alt Stock Available
            Inventory-->>Order: Reserved
        else Insufficient Stock
            Inventory-->>Order: Failed
            Order->>Inventory: Rollback Previous Reservations
            Order-->>API: Order Failed
            API-->>Client: 400 Bad Request
        end
    end
    
    Order->>Order: Calculate Total
    Order->>Order: Set Status: PENDING
    Order->>Order: Save Order
    
    Order-->>API: Order Created
    API-->>Client: 200 OK with Order ID
```

## Component Responsibilities

### Consul Server
- **Service Registry**: Maintains catalog of all services
- **Certificate Authority**: Issues and rotates mTLS certificates
- **Configuration Store**: Stores traffic management configs
- **Health Aggregation**: Tracks service health status
- **Intention Enforcement**: Coordinates authorization policies

### Envoy Sidecar Proxy
- **Service Discovery**: Queries Consul for service endpoints
- **mTLS Termination**: Establishes encrypted connections
- **Load Balancing**: Distributes requests across instances
- **Health Checking**: Monitors upstream service health
- **Metrics Collection**: Exposes Prometheus metrics
- **Trace Propagation**: Forwards distributed trace headers
- **Circuit Breaking**: Prevents cascade failures
- **Retry Logic**: Handles transient failures

### Application Services
- **Business Logic**: Core service functionality
- **Health Endpoints**: Report service health
- **Metrics Endpoints**: Expose application metrics
- **Trace Context**: Propagate trace IDs in logs

### Observability Stack
- **Prometheus**: Scrapes metrics every 15 seconds
- **Jaeger**: Collects and visualizes distributed traces
- **Grafana**: Provides unified visualization dashboard

## Network Topology

```
consul-mesh (bridge network)
├── consul-server (8500, 8502, 8600)
├── prometheus (9090)
├── jaeger (16686, 14268, 6831)
├── grafana (3000)
├── inventory-service (8083)
├── inventory-sidecar (9102, 19000)
├── product-service (8081)
├── product-sidecar (9102, 19001)
├── product-service-v2 (8081)
├── product-v2-sidecar (9102, 19004)
├── order-service (8082)
├── order-sidecar (9102, 19002)
├── api-gateway (8080)
└── api-gateway-sidecar (9102, 19003)
```

## Port Allocation

| Service | Application Port | Sidecar Port | Metrics Port | Admin Port |
|---------|-----------------|--------------|--------------|------------|
| Inventory | 8083 | 21000 | 9102 | 19000 |
| Product v1 | 8081 | 21001 | 9103 | 19001 |
| Product v2 | 8081 | 21004 | 9106 | 19004 |
| Order | 8082 | 21002 | 9104 | 19002 |
| API Gateway | 8080 | 21003 | 9105 | 19003 |

## Deployment Sequence

1. **Infrastructure Layer**
   - Consul Server starts first
   - Prometheus, Jaeger, Grafana start in parallel

2. **Leaf Services**
   - Inventory Service (no dependencies)
   - Inventory Sidecar registers with Consul

3. **Mid-Tier Services**
   - Product Service (depends on Inventory)
   - Order Service (depends on Inventory)
   - Sidecars register and configure upstreams

4. **Gateway Layer**
   - API Gateway (depends on Product and Order)
   - Gateway Sidecar configures multiple upstreams

5. **Configuration Application**
   - Service intentions applied
   - Traffic management configs applied

## Failure Scenarios

### Service Instance Failure
1. Health check fails (3 consecutive failures)
2. Consul marks instance as unhealthy
3. Envoy stops routing to failed instance
4. Traffic automatically routes to healthy instances
5. If all instances fail, failover to backup subset

### Network Partition
1. Service loses connection to Consul
2. Envoy uses last known good configuration
3. Continues serving with cached service list
4. Reconnects when network restored
5. Syncs latest configuration from Consul

### Certificate Expiration
1. Consul issues certificates with TTL
2. Envoy automatically requests renewal
3. New certificate issued before expiration
4. Zero-downtime certificate rotation
5. Old certificate revoked after grace period

## Scaling Considerations

### Horizontal Scaling
- Add more service instances
- Consul automatically discovers new instances
- Envoy load balances across all healthy instances
- No configuration changes required

### Vertical Scaling
- Increase container resources in docker-compose.yml
- Adjust JVM heap sizes in Dockerfiles
- Update health check timeouts if needed

### Performance Tuning
- Connection pooling in Envoy
- Circuit breaker thresholds
- Retry policies and timeouts
- Load balancing algorithms

---

This architecture provides a production-ready foundation for microservices with comprehensive service mesh capabilities.
