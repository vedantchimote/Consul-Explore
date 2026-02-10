# Glossary

A comprehensive glossary of service mesh and Consul Connect terminology.

## A

### API Gateway
The entry point service that routes external requests to internal microservices. Acts as a reverse proxy and can handle cross-cutting concerns like authentication and rate limiting.

### Alertmanager
A component that handles alerts from Prometheus, including deduplication, grouping, and routing to notification channels.

## C

### Canary Deployment
A deployment strategy where a new version is gradually rolled out to a small subset of users before full deployment. Allows testing in production with minimal risk.

### Certificate Authority (CA)
A trusted entity that issues digital certificates. In Consul Connect, Consul acts as the CA for service mesh certificates.

### Circuit Breaker
A design pattern that prevents cascading failures by failing fast when a service is unavailable. Automatically "opens" after threshold failures and "closes" when service recovers.

### Consul
A service mesh solution providing service discovery, configuration, and segmentation. Developed by HashiCorp.

### Consul Connect
The service mesh feature of Consul that provides secure service-to-service communication with automatic TLS encryption and authorization.

### Control Plane
The part of the service mesh that manages configuration and policy. In Consul Connect, this is the Consul server.

## D

### Data Plane
The part of the service mesh that handles actual data traffic. In Consul Connect, this is the Envoy sidecar proxies.

### Distributed Tracing
The practice of tracking requests as they flow through multiple services, allowing visualization of the entire request path and identification of bottlenecks.

### Docker Compose
A tool for defining and running multi-container Docker applications using a YAML configuration file.

## E

### Envoy
A high-performance proxy designed for cloud-native applications. Used as the sidecar proxy in Consul Connect.

### Eventual Consistency
A consistency model where updates to a distributed system will eventually propagate to all nodes, but may not be immediately consistent.

## F

### Failover
The automatic switching to a backup service or instance when the primary becomes unavailable.

### Fault Injection
The practice of deliberately introducing failures to test system resilience and recovery mechanisms.

## G

### Grafana
An open-source platform for monitoring and observability, providing visualization and dashboards for metrics and traces.

### gRPC
A high-performance RPC framework that uses HTTP/2 and Protocol Buffers. Used by Consul for communication between agents and servers.

## H

### Health Check
A mechanism to verify that a service is functioning correctly. Can be HTTP, TCP, script-based, or TTL-based.

### Horizontal Scaling
Adding more instances of a service to handle increased load, as opposed to vertical scaling (adding more resources to existing instances).

## I

### Intention
In Consul Connect, a policy that defines which services are allowed to communicate with each other. Part of the zero-trust security model.

### Idempotency
The property where an operation can be applied multiple times without changing the result beyond the initial application.

## J

### Jaeger
An open-source distributed tracing system for monitoring and troubleshooting microservices-based architectures.

### JSON
JavaScript Object Notation, a lightweight data interchange format commonly used in REST APIs.

## L

### Load Balancer
A component that distributes incoming requests across multiple service instances to optimize resource utilization and reliability.

### Load Balancing Algorithm
The strategy used to distribute requests. Common algorithms include round-robin, least-request, and random.

## M

### Mesh
Short for service mesh. A dedicated infrastructure layer for handling service-to-service communication.

### Microservices
An architectural style where an application is composed of small, independent services that communicate over a network.

### mTLS (Mutual TLS)
A security protocol where both client and server authenticate each other using certificates, providing two-way authentication and encryption.

## O

### Observability
The ability to understand the internal state of a system by examining its outputs (metrics, logs, and traces).

### OpenTracing
A vendor-neutral API for distributed tracing. Jaeger implements the OpenTracing specification.

## P

### Prometheus
An open-source monitoring and alerting toolkit designed for reliability and scalability.

### PromQL
Prometheus Query Language, used to query and aggregate time-series metrics data.

### Proxy
An intermediary that sits between a client and server, forwarding requests and responses. In service mesh, each service has a sidecar proxy.

## R

### Rate Limiting
Controlling the rate at which requests are processed to prevent overload and ensure fair resource allocation.

### Resilience
The ability of a system to handle and recover from failures gracefully.

### REST (Representational State Transfer)
An architectural style for designing networked applications, typically using HTTP methods (GET, POST, PUT, DELETE).

### Retry Logic
Automatically retrying failed requests with configurable backoff strategies to handle transient failures.

### Round Robin
A load balancing algorithm that distributes requests evenly across all available instances in sequence.

## S

### Saga Pattern
A design pattern for managing distributed transactions by breaking them into a sequence of local transactions with compensating actions for rollback.

### Service Discovery
The automatic detection of services in a network, allowing services to find and communicate with each other without hardcoded addresses.

### Service Instance
A single running copy of a service. Multiple instances can run for high availability and load distribution.

### Service Mesh
A dedicated infrastructure layer for managing service-to-service communication, providing features like service discovery, load balancing, encryption, and observability.

### Service Registry
A database of available service instances and their locations. In Consul Connect, this is maintained by the Consul server.

### Service Resolver
A Consul Connect configuration that defines how to discover and route to service instances, including load balancing and failover rules.

### Service Router
A Consul Connect configuration that defines routing rules based on request attributes like headers, paths, or query parameters.

### Sidecar Proxy
A proxy that runs alongside each service instance, handling all network communication on behalf of the service.

### Span
In distributed tracing, a single unit of work within a trace, representing an operation in a service.

### Splitter
Short for Traffic Splitter. A Consul Connect configuration that distributes traffic across service versions by percentage.

## T

### TLS (Transport Layer Security)
A cryptographic protocol for secure communication over a network. The successor to SSL.

### Trace
In distributed tracing, a complete record of a request's journey through multiple services, composed of multiple spans.

### Traffic Management
The practice of controlling how requests are routed between services, including routing rules, traffic splitting, and failover.

### Traffic Splitting
Distributing traffic between different service versions based on percentages, useful for canary deployments and A/B testing.

## U

### Upstream
In proxy terminology, the destination service that a proxy forwards requests to.

### Upstream Service
A service that another service depends on and makes requests to.

## Z

### Zero-Trust Security
A security model where no service is trusted by default, and all communication must be explicitly authorized.

## Acronyms

| Acronym | Full Term | Description |
|---------|-----------|-------------|
| **API** | Application Programming Interface | Interface for software components to communicate |
| **CA** | Certificate Authority | Entity that issues digital certificates |
| **CRUD** | Create, Read, Update, Delete | Basic database operations |
| **DNS** | Domain Name System | System for resolving domain names to IP addresses |
| **gRPC** | gRPC Remote Procedure Call | High-performance RPC framework |
| **HTTP** | Hypertext Transfer Protocol | Protocol for web communication |
| **HTTPS** | HTTP Secure | HTTP with TLS encryption |
| **JSON** | JavaScript Object Notation | Data interchange format |
| **JWT** | JSON Web Token | Compact token format for authentication |
| **mTLS** | Mutual TLS | Two-way TLS authentication |
| **REST** | Representational State Transfer | Architectural style for APIs |
| **RPC** | Remote Procedure Call | Protocol for executing code on remote systems |
| **TLS** | Transport Layer Security | Cryptographic protocol for secure communication |
| **TTL** | Time To Live | Duration before data expires |
| **UI** | User Interface | Visual interface for users |
| **URL** | Uniform Resource Locator | Web address |
| **YAML** | YAML Ain't Markup Language | Human-readable data serialization format |

## Related Concepts

### Service Mesh vs API Gateway

| Aspect | Service Mesh | API Gateway |
|--------|-------------|-------------|
| **Scope** | Service-to-service (east-west) | Client-to-service (north-south) |
| **Location** | Between services | At edge |
| **Purpose** | Internal communication | External access |
| **Features** | mTLS, discovery, observability | Auth, rate limiting, routing |

### Synchronous vs Asynchronous Communication

| Aspect | Synchronous | Asynchronous |
|--------|-------------|--------------|
| **Pattern** | Request-response | Fire-and-forget |
| **Coupling** | Tight | Loose |
| **Complexity** | Lower | Higher |
| **Resilience** | Lower | Higher |
| **Example** | HTTP/REST | Message queues |

### Consul Connect vs Istio

| Feature | Consul Connect | Istio |
|---------|---------------|-------|
| **Complexity** | Lower | Higher |
| **Learning Curve** | Gentler | Steeper |
| **Features** | Core mesh features | Extensive features |
| **Kubernetes** | Optional | Primary focus |
| **Maturity** | Mature | Very mature |

---

> [!TIP]
> Use the search function (top right) to quickly find terms in this glossary!
