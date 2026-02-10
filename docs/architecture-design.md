# System Design

This page provides a detailed look at the system design and architecture decisions.

## Design Principles

### 1. Microservices Architecture

The system follows microservices principles:

```mermaid
graph TB
    subgraph "Design Principles"
        A[Single Responsibility]
        B[Loose Coupling]
        C[High Cohesion]
        D[Independent Deployment]
        E[Technology Diversity]
    end
    
    A --> F[Each service has one job]
    B --> G[Services communicate via APIs]
    C --> H[Related functionality grouped]
    D --> I[Deploy without affecting others]
    E --> J[Choose best tool per service]
    
    style A fill:#42b983
    style B fill:#42b983
    style C fill:#42b983
    style D fill:#42b983
    style E fill:#42b983
```

### 2. Service Mesh Pattern

Using Consul Connect for:
- **Service Discovery**: Automatic registration and discovery
- **Security**: mTLS encryption and authorization
- **Observability**: Metrics, tracing, and logging
- **Traffic Management**: Routing, splitting, and failover

### 3. Sidecar Proxy Pattern

Each service has an Envoy sidecar proxy:

```mermaid
graph LR
    subgraph "Service Instance"
        A[Application<br/>:8081] 
        B[Envoy Proxy<br/>:21001]
    end
    
    subgraph "Another Service"
        C[Envoy Proxy<br/>:21002]
        D[Application<br/>:8082]
    end
    
    A -->|localhost| B
    B -->|mTLS| C
    C -->|localhost| D
    
    style A fill:#e1f5ff
    style B fill:#fff4e6
    style C fill:#fff4e6
    style D fill:#e1f5ff
```

**Benefits:**
- Application code stays simple
- Proxy handles complexity
- Language-agnostic
- Centralized configuration

## Service Design

### API Gateway

**Purpose**: Entry point for external requests

**Responsibilities:**
- Request routing
- Authentication (future)
- Rate limiting (future)
- Trace initiation

**Design Pattern**: API Gateway pattern

```mermaid
graph LR
    A[Client] -->|HTTP| B[API Gateway]
    B -->|Route| C[Product Service]
    B -->|Route| D[Order Service]
    
    style B fill:#42b983
```

**Key Features:**
- Aggregates backend services
- Provides unified API
- Handles cross-cutting concerns

### Product Service

**Purpose**: Product catalog management

**Responsibilities:**
- Product CRUD operations
- Stock level queries
- Product search (future)

**Design Pattern**: Repository pattern

```mermaid
classDiagram
    class ProductController {
        +getAllProducts()
        +getProductById()
        +createProduct()
        +updateProduct()
    }
    
    class ProductRepository {
        +findAll()
        +findById()
        +save()
    }
    
    class InventoryClient {
        +getStockLevel()
    }
    
    ProductController --> ProductRepository
    ProductController --> InventoryClient
```

### Order Service

**Purpose**: Order processing

**Responsibilities:**
- Order creation
- Inventory reservation
- Order status management
- Rollback on failure

**Design Pattern**: Saga pattern (compensating transactions)

```mermaid
sequenceDiagram
    participant Client
    participant Order
    participant Inventory
    
    Client->>Order: Create Order
    
    loop For each item
        Order->>Inventory: Reserve Stock
        alt Success
            Inventory-->>Order: Reserved
        else Failure
            Order->>Inventory: Rollback Previous
            Order-->>Client: Order Failed
        end
    end
    
    Order-->>Client: Order Created
```

### Inventory Service

**Purpose**: Inventory tracking

**Responsibilities:**
- Stock level management
- Stock reservation
- Stock release

**Design Pattern**: Repository pattern with thread-safe operations

```mermaid
classDiagram
    class InventoryController {
        +getInventory()
        +reserveStock()
        +releaseStock()
        +updateStock()
    }
    
    class InventoryRepository {
        +findByProductId()
        +reserveStock()
        +releaseStock()
    }
    
    class Inventory {
        -productId
        -quantity
        -reserved
        +getAvailable()
        +canReserve()
    }
    
    InventoryController --> InventoryRepository
    InventoryRepository --> Inventory
```

## Data Flow

### Product Query Flow

```mermaid
sequenceDiagram
    participant Client
    participant API as API Gateway
    participant Product as Product Service
    participant Inventory as Inventory Service
    
    Client->>API: GET /products
    API->>Product: GET /products
    
    loop For each product
        Product->>Inventory: GET /inventory/:id
        Inventory-->>Product: Stock level
    end
    
    Product-->>API: Products with stock
    API-->>Client: JSON Response
```

### Order Creation Flow

```mermaid
sequenceDiagram
    participant Client
    participant API as API Gateway
    participant Order as Order Service
    participant Inventory as Inventory Service
    
    Client->>API: POST /orders
    API->>Order: POST /orders
    
    loop For each item
        Order->>Inventory: POST /inventory/:id/reserve
        alt Stock Available
            Inventory-->>Order: Reserved
        else Insufficient Stock
            Order->>Inventory: Rollback
            Order-->>API: 400 Bad Request
            API-->>Client: Error
        end
    end
    
    Order->>Order: Calculate Total
    Order->>Order: Save Order
    Order-->>API: Order Created
    API-->>Client: 200 OK
```

## Communication Patterns

### Synchronous Communication

All service-to-service communication is synchronous HTTP/REST:

**Advantages:**
- Simple to implement
- Easy to debug
- Request-response pattern

**Considerations:**
- Requires services to be available
- Can create cascading failures
- Mitigated by circuit breakers

### Service Discovery

Services discover each other through Consul:

```mermaid
graph TB
    A[Service Starts] --> B[Register with Consul]
    B --> C[Consul Assigns Certificate]
    C --> D[Service Ready]
    
    E[Client Needs Service] --> F[Query Consul]
    F --> G[Get Healthy Instances]
    G --> H[Connect via mTLS]
    
    style D fill:#d4edda
    style H fill:#d4edda
```

## Security Design

### Zero-Trust Model

No service trusts any other by default:

```mermaid
graph TB
    A[Service A] -->|Request| B{Service Intention?}
    B -->|Allow| C[Service B]
    B -->|Deny| D[403 Forbidden]
    
    style C fill:#d4edda
    style D fill:#f8d7da
```

### mTLS Encryption

All service communication is encrypted:

```mermaid
sequenceDiagram
    participant A as Service A
    participant Consul
    participant B as Service B
    
    A->>Consul: Request Certificate
    Consul-->>A: Issue Certificate
    
    B->>Consul: Request Certificate
    Consul-->>B: Issue Certificate
    
    A->>B: mTLS Handshake
    B->>B: Verify Certificate
    B-->>A: Connection Established
    
    A->>B: Encrypted Request
    B-->>A: Encrypted Response
```

### Certificate Lifecycle

```mermaid
stateDiagram-v2
    [*] --> Requested: Service Starts
    Requested --> Issued: Consul CA Signs
    Issued --> Active: Certificate Valid
    Active --> Renewing: Near Expiration
    Renewing --> Active: New Certificate
    Active --> Revoked: Service Stops
    Revoked --> [*]
```

## Resilience Design

### Health Checking

Multiple layers of health checks:

```mermaid
graph TB
    A[Application Health] --> B[HTTP /health endpoint]
    C[Proxy Health] --> D[Envoy admin endpoint]
    E[Consul Health] --> F[Service catalog]
    
    B --> G[Healthy]
    D --> G
    F --> G
    
    G --> H[Route Traffic]
    
    style G fill:#d4edda
    style H fill:#d4edda
```

### Failover Strategy

```mermaid
graph LR
    A[Request] --> B{Primary Healthy?}
    B -->|Yes| C[Route to Primary]
    B -->|No| D{Secondary Healthy?}
    D -->|Yes| E[Route to Secondary]
    D -->|No| F[503 Service Unavailable]
    
    style C fill:#d4edda
    style E fill:#fff3cd
    style F fill:#f8d7da
```

### Circuit Breaker Pattern

```mermaid
stateDiagram-v2
    [*] --> Closed: Normal Operation
    Closed --> Open: Failure Threshold
    Open --> HalfOpen: Timeout Expires
    HalfOpen --> Closed: Success
    HalfOpen --> Open: Failure
    
    note right of Closed
        Requests pass through
        Failures counted
    end note
    
    note right of Open
        Requests fail fast
        No backend calls
    end note
    
    note right of HalfOpen
        Limited requests
        Test recovery
    end note
```

## Observability Design

### Three Pillars

```mermaid
graph TB
    subgraph "Observability"
        A[Metrics]
        B[Traces]
        C[Logs]
    end
    
    A --> D[What is happening?]
    B --> E[Where is the problem?]
    C --> F[Why did it happen?]
    
    D --> G[Prometheus]
    E --> H[Jaeger]
    F --> I[Docker Logs]
    
    style A fill:#fff4e6
    style B fill:#e8f5e9
    style C fill:#e1f5ff
```

### Metrics Collection

```mermaid
graph LR
    A[Envoy Proxy] -->|Expose| B[Metrics Endpoint :9102]
    B -->|Scrape| C[Prometheus]
    C -->|Query| D[Grafana]
    C -->|Alert| E[Alertmanager]
    
    style C fill:#fff4e6
    style D fill:#f3e5f5
```

### Distributed Tracing

```mermaid
sequenceDiagram
    participant Client
    participant API
    participant Product
    participant Inventory
    
    Note over Client,Inventory: Trace ID: abc-123
    
    Client->>API: Request (Trace ID)
    Note over API: Span 1: API Gateway
    
    API->>Product: Request (Trace ID)
    Note over Product: Span 2: Product Service
    
    Product->>Inventory: Request (Trace ID)
    Note over Inventory: Span 3: Inventory Service
    
    Inventory-->>Product: Response
    Product-->>API: Response
    API-->>Client: Response
    
    Note over Client,Inventory: All spans linked by Trace ID
```

## Scalability Design

### Horizontal Scaling

Services can scale independently:

```mermaid
graph TB
    subgraph "Load Balancer"
        LB[Envoy Proxy]
    end
    
    subgraph "Product Service Instances"
        P1[Instance 1]
        P2[Instance 2]
        P3[Instance 3]
    end
    
    LB -->|Round Robin| P1
    LB -->|Round Robin| P2
    LB -->|Round Robin| P3
    
    style LB fill:#42b983
```

### Stateless Design

All services are stateless:
- No session state stored
- All data in requests
- Can scale freely
- Easy to replace instances

## Configuration Management

### Centralized Configuration

```mermaid
graph TB
    A[Consul KV Store] --> B[Service Intentions]
    A --> C[Traffic Rules]
    A --> D[Health Checks]
    
    B --> E[Envoy Proxy]
    C --> E
    D --> E
    
    E --> F[Service Instance]
    
    style A fill:#ffd6e0
    style E fill:#fff4e6
```

### Configuration Hierarchy

```mermaid
graph LR
    A[Service Defaults] --> B[Service Resolver]
    B --> C[Service Splitter]
    C --> D[Service Router]
    
    D --> E[Final Routing Decision]
    
    style E fill:#42b983
```

## Design Trade-offs

### Consistency vs Availability

**Choice**: Eventual consistency

**Rationale:**
- Better availability
- Acceptable for demo
- Simpler implementation

### Synchronous vs Asynchronous

**Choice**: Synchronous HTTP

**Rationale:**
- Simpler to understand
- Easier to debug
- Sufficient for demo scale

### Monolith vs Microservices

**Choice**: Microservices

**Rationale:**
- Demonstrates service mesh
- Shows distributed patterns
- Portfolio value

## Future Enhancements

Potential improvements:

1. **Authentication/Authorization**
   - JWT tokens
   - OAuth2 integration
   - User management

2. **Async Communication**
   - Message queues
   - Event-driven architecture
   - CQRS pattern

3. **Data Persistence**
   - PostgreSQL databases
   - Redis caching
   - Data replication

4. **Advanced Patterns**
   - API versioning
   - GraphQL gateway
   - gRPC services

---

This design balances simplicity with production-readiness, making it ideal for learning and demonstration purposes.
