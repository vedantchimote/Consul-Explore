# Design Document: Consul Connect Service Mesh Project

## Overview

This design specifies a production-ready Consul Connect service mesh implementation for learning and portfolio demonstration. The system consists of four microservices (API Gateway, Product Service, Order Service, and Inventory Service) orchestrated through Docker Compose, with Consul providing service discovery, secure mTLS communication, traffic management, and observability.

The architecture demonstrates key service mesh patterns including zero-trust security with service intentions, intelligent traffic routing and splitting, automatic failover, comprehensive health checking, and full observability through metrics, tracing, and logging. The project is designed to be easily deployable, well-documented, and suitable for demonstrating professional-level understanding of service mesh concepts.

### Architecture Diagram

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
        API[API Gateway<br/>Application]
        API_Proxy[Envoy Sidecar<br/>Proxy]
    end
    
    subgraph "Product Service"
        Product[Product Service<br/>Application]
        Product_Proxy[Envoy Sidecar<br/>Proxy]
    end
    
    subgraph "Order Service"
        Order[Order Service<br/>Application]
        Order_Proxy[Envoy Sidecar<br/>Proxy]
    end
    
    subgraph "Inventory Service"
        Inventory[Inventory Service<br/>Application]
        Inventory_Proxy[Envoy Sidecar<br/>Proxy]
    end
    
    Client -->|HTTP| API
    API -->|localhost| API_Proxy
    API_Proxy -->|mTLS| Product_Proxy
    API_Proxy -->|mTLS| Order_Proxy
    Order_Proxy -->|mTLS| Inventory_Proxy
    Product_Proxy -->|mTLS| Inventory_Proxy
    
    API_Proxy -.->|Register/Discover| Consul
    Product_Proxy -.->|Register/Discover| Consul
    Order_Proxy -.->|Register/Discover| Consul
    Inventory_Proxy -.->|Register/Discover| Consul
    
    API_Proxy -.->|Metrics| Prometheus
    Product_Proxy -.->|Metrics| Prometheus
    Order_Proxy -.->|Metrics| Prometheus
    Inventory_Proxy -.->|Metrics| Prometheus
    
    API_Proxy -.->|Traces| Jaeger
    Product_Proxy -.->|Traces| Jaeger
    Order_Proxy -.->|Traces| Jaeger
    Inventory_Proxy -.->|Traces| Jaeger
    
    Prometheus -->|Query| Grafana
    Jaeger -->|Query| Grafana
```

### Service Communication Flow

```mermaid
sequenceDiagram
    participant Client
    participant API as API Gateway
    participant API_Proxy as API Envoy
    participant Consul
    participant Product_Proxy as Product Envoy
    participant Product as Product Service
    
    Client->>API: GET /products
    API->>API_Proxy: Forward to Product Service
    API_Proxy->>Consul: Discover Product Service
    Consul-->>API_Proxy: Healthy instances
    API_Proxy->>API_Proxy: Check Service Intention
    API_Proxy->>Product_Proxy: mTLS Request
    Product_Proxy->>Product_Proxy: Verify Certificate
    Product_Proxy->>Product: localhost:8080
    Product-->>Product_Proxy: Response
    Product_Proxy-->>API_Proxy: mTLS Response
    API_Proxy-->>API: Response
    API-->>Client: JSON Response
    
    Note over API_Proxy,Product_Proxy: All communication encrypted with mTLS
    Note over API_Proxy,Consul: Service intentions enforced
```

## Architecture

### System Components

**Consul Server**
- Runs in development mode for simplified setup
- Acts as service registry and catalog
- Provides certificate authority for mTLS
- Stores service mesh configuration (intentions, routers, splitters, resolvers)
- Exposes UI on port 8500 for visualization
- Maintains health check status for all services

**Microservices**
1. **API Gateway** (Port 8080)
   - Entry point for external requests
   - Routes to Product and Order services
   - Implements request validation and transformation
   - Initiates distributed traces

2. **Product Service** (Port 8081)
   - Manages product catalog
   - Depends on Inventory Service for stock levels
   - Implements caching for performance
   - Exposes REST API for product operations

3. **Order Service** (Port 8082)
   - Handles order creation and management
   - Depends on Inventory Service for stock validation
   - Implements order state machine
   - Exposes REST API for order operations

4. **Inventory Service** (Port 8083)
   - Tracks inventory levels
   - No external dependencies (leaf service)
   - Implements stock reservation logic
   - Exposes REST API for inventory queries

**Envoy Sidecar Proxies**
- Deployed alongside each service via Docker Compose
- Handles service discovery through Consul
- Establishes mTLS connections using Consul-issued certificates
- Enforces service intentions (authorization policies)
- Collects metrics and trace data
- Performs health checking and load balancing

**Observability Stack**
- **Prometheus**: Scrapes metrics from Envoy proxies every 15 seconds
- **Jaeger**: Collects distributed traces with 100% sampling for demo
- **Grafana**: Visualizes metrics and traces with pre-configured dashboards

### Deployment Architecture

The system uses Docker Compose with the following network topology:

```yaml
networks:
  consul-mesh:
    driver: bridge
```

All services connect to the `consul-mesh` network, enabling container-to-container communication. Services communicate only through their sidecar proxies, never directly.

### Service Registration Pattern

Each service registers with Consul using the following pattern:

1. Service starts and binds to localhost on its designated port
2. Sidecar proxy starts and registers with Consul
3. Registration includes:
   - Service name and ID
   - Service address and port
   - Health check configuration
   - Service metadata and tags
4. Consul assigns the service a certificate for mTLS
5. Proxy begins accepting connections on the service port

## Components and Interfaces

### Consul Server Component

**Responsibilities:**
- Service registry and catalog management
- Certificate authority for service mesh
- Configuration storage for traffic management
- Health check aggregation
- Service intention enforcement coordination

**Interfaces:**
- HTTP API (port 8500): Service registration, discovery, configuration
- DNS interface (port 8600): DNS-based service discovery
- gRPC API (port 8502): Streaming service updates to proxies
- UI (port 8500): Web interface for visualization

**Configuration:**
```hcl
# Consul server configuration
datacenter = "dc1"
data_dir = "/consul/data"
server = true
bootstrap_expect = 1
ui_config {
  enabled = true
}
connect {
  enabled = true
}
ports {
  grpc = 8502
}
```

### API Gateway Service

**Responsibilities:**
- External request handling
- Request routing to backend services
- Request validation and transformation
- Trace initiation
- Error handling and response formatting

**Interfaces:**
- HTTP REST API (port 8080):
  - `GET /products` - List products
  - `GET /products/:id` - Get product details
  - `POST /orders` - Create order
  - `GET /orders/:id` - Get order details
  - `GET /health` - Health check endpoint

**Dependencies:**
- Product Service (via Envoy proxy)
- Order Service (via Envoy proxy)

**Service Definition:**
```json
{
  "service": {
    "name": "api-gateway",
    "port": 8080,
    "connect": {
      "sidecar_service": {
        "proxy": {
          "upstreams": [
            {
              "destination_name": "product-service",
              "local_bind_port": 9001
            },
            {
              "destination_name": "order-service",
              "local_bind_port": 9002
            }
          ]
        }
      }
    },
    "checks": [
      {
        "http": "http://localhost:8080/health",
        "interval": "10s",
        "timeout": "2s"
      }
    ]
  }
}
```

### Product Service

**Responsibilities:**
- Product catalog management
- Product search and filtering
- Stock level queries via Inventory Service
- Product data caching

**Interfaces:**
- HTTP REST API (port 8081):
  - `GET /products` - List all products
  - `GET /products/:id` - Get product by ID
  - `POST /products` - Create product
  - `PUT /products/:id` - Update product
  - `GET /health` - Health check endpoint

**Dependencies:**
- Inventory Service (via Envoy proxy)

**Service Definition:**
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
    },
    "checks": [
      {
        "http": "http://localhost:8081/health",
        "interval": "10s",
        "timeout": "2s"
      }
    ]
  }
}
```

### Order Service

**Responsibilities:**
- Order creation and management
- Order state transitions
- Inventory validation via Inventory Service
- Order history tracking

**Interfaces:**
- HTTP REST API (port 8082):
  - `POST /orders` - Create new order
  - `GET /orders/:id` - Get order by ID
  - `GET /orders` - List orders
  - `PUT /orders/:id/status` - Update order status
  - `GET /health` - Health check endpoint

**Dependencies:**
- Inventory Service (via Envoy proxy)

**Service Definition:**
```json
{
  "service": {
    "name": "order-service",
    "port": 8082,
    "connect": {
      "sidecar_service": {
        "proxy": {
          "upstreams": [
            {
              "destination_name": "inventory-service",
              "local_bind_port": 9004
            }
          ]
        }
      }
    },
    "checks": [
      {
        "http": "http://localhost:8082/health",
        "interval": "10s",
        "timeout": "2s"
      }
    ]
  }
}
```

### Inventory Service

**Responsibilities:**
- Inventory level tracking
- Stock availability checks
- Stock reservation and release
- Inventory updates

**Interfaces:**
- HTTP REST API (port 8083):
  - `GET /inventory/:productId` - Get stock level
  - `POST /inventory/:productId/reserve` - Reserve stock
  - `POST /inventory/:productId/release` - Release stock
  - `PUT /inventory/:productId` - Update stock level
  - `GET /health` - Health check endpoint

**Dependencies:**
- None (leaf service)

**Service Definition:**
```json
{
  "service": {
    "name": "inventory-service",
    "port": 8083,
    "connect": {
      "sidecar_service": {}
    },
    "checks": [
      {
        "http": "http://localhost:8083/health",
        "interval": "10s",
        "timeout": "2s"
      }
    ]
  }
}
```

### Envoy Sidecar Proxy

**Responsibilities:**
- Service discovery via Consul
- mTLS connection establishment
- Service intention enforcement
- Load balancing across service instances
- Metrics collection and exposure
- Distributed trace propagation
- Circuit breaking and retry logic

**Configuration:**
- Bootstrap configuration provided by Consul
- Dynamic configuration via xDS protocol
- Metrics exposed on port 9102 (Prometheus format)
- Admin interface on port 19000

**Key Features:**
- Automatic certificate rotation
- Connection pooling
- Request timeout enforcement
- Health-based load balancing
- Trace header propagation (B3, Jaeger)

## Data Models

### Service Registration Model

```typescript
interface ServiceRegistration {
  ID: string;              // Unique service instance ID
  Name: string;            // Service name (e.g., "product-service")
  Tags: string[];          // Service tags for filtering
  Address: string;         // Service IP address
  Port: number;            // Service port
  Meta: {                  // Service metadata
    version: string;
    environment: string;
  };
  Connect: {               // Connect configuration
    SidecarService: {
      Proxy: {
        Upstreams: Upstream[];
        Config: ProxyConfig;
      };
    };
  };
  Checks: HealthCheck[];   // Health check definitions
}

interface Upstream {
  DestinationName: string;  // Target service name
  LocalBindPort: number;    // Local port for upstream
  Config: {
    Limits: {
      MaxConnections: number;
      MaxPendingRequests: number;
    };
  };
}

interface HealthCheck {
  HTTP?: string;            // HTTP health check URL
  TCP?: string;             // TCP health check address
  Interval: string;         // Check interval (e.g., "10s")
  Timeout: string;          // Check timeout (e.g., "2s")
  DeregisterCriticalServiceAfter: string;
}
```

### Service Intention Model

```typescript
interface ServiceIntention {
  SourceName: string;       // Source service name
  DestinationName: string;  // Destination service name
  Action: "allow" | "deny"; // Allow or deny communication
  Description: string;      // Human-readable description
  Meta: {
    created_by: string;
    purpose: string;
  };
}
```

### Traffic Router Configuration

```typescript
interface ServiceRouter {
  Kind: "service-router";
  Name: string;             // Service name
  Routes: Route[];          // Routing rules
}

interface Route {
  Match: {
    HTTP: {
      PathPrefix?: string;
      PathExact?: string;
      Header?: HeaderMatch[];
      QueryParam?: QueryMatch[];
    };
  };
  Destination: {
    Service: string;
    ServiceSubset?: string;
    PrefixRewrite?: string;
  };
}

interface HeaderMatch {
  Name: string;
  Present?: boolean;
  Exact?: string;
  Prefix?: string;
  Regex?: string;
}
```

### Traffic Splitter Configuration

```typescript
interface ServiceSplitter {
  Kind: "service-splitter";
  Name: string;             // Service name
  Splits: Split[];          // Traffic split rules
}

interface Split {
  Weight: number;           // Percentage (0-100)
  Service: string;          // Target service name
  ServiceSubset?: string;   // Target service subset
}
```

### Service Resolver Configuration

```typescript
interface ServiceResolver {
  Kind: "service-resolver";
  Name: string;             // Service name
  DefaultSubset?: string;   // Default subset
  Subsets: {
    [key: string]: {
      Filter: string;       // Subset filter expression
    };
  };
  LoadBalancer: {
    Policy: "round_robin" | "least_request" | "random";
    LeastRequestConfig?: {
      ChoiceCount: number;
    };
  };
  Failover: {
    [subset: string]: {
      Service?: string;
      ServiceSubset?: string;
      Datacenters?: string[];
    };
  };
  ConnectTimeout: string;   // Connection timeout
}
```

### Product Model

```typescript
interface Product {
  id: string;
  name: string;
  description: string;
  price: number;
  category: string;
  stockLevel?: number;      // Fetched from Inventory Service
  createdAt: Date;
  updatedAt: Date;
}
```

### Order Model

```typescript
interface Order {
  id: string;
  customerId: string;
  items: OrderItem[];
  status: "pending" | "confirmed" | "shipped" | "delivered" | "cancelled";
  totalAmount: number;
  createdAt: Date;
  updatedAt: Date;
}

interface OrderItem {
  productId: string;
  quantity: number;
  price: number;
}
```

### Inventory Model

```typescript
interface Inventory {
  productId: string;
  quantity: number;
  reserved: number;
  available: number;        // quantity - reserved
  lastUpdated: Date;
}
```

### Metrics Model

```typescript
interface ServiceMetrics {
  serviceName: string;
  timestamp: Date;
  requestRate: number;      // Requests per second
  errorRate: number;        // Errors per second
  p50Latency: number;       // 50th percentile latency (ms)
  p95Latency: number;       // 95th percentile latency (ms)
  p99Latency: number;       // 99th percentile latency (ms)
  activeConnections: number;
  upstreamHealth: {
    [service: string]: "healthy" | "unhealthy";
  };
}
```

### Trace Model

```typescript
interface Trace {
  traceId: string;
  spans: Span[];
  duration: number;
  services: string[];
}

interface Span {
  spanId: string;
  parentSpanId?: string;
  operationName: string;
  serviceName: string;
  startTime: Date;
  duration: number;
  tags: {
    [key: string]: string | number | boolean;
  };
  logs: SpanLog[];
}

interface SpanLog {
  timestamp: Date;
  fields: {
    [key: string]: any;
  };
}
```

## 