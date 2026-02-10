# Implementation Plan: Consul Connect Service Mesh Project

## Overview

This implementation plan breaks down the Consul Connect service mesh project into discrete, actionable tasks. The project will be implemented using Java with Spring Boot for the microservices, Docker Compose for orchestration, and Consul Connect for service mesh capabilities. The implementation follows an incremental approach, building core infrastructure first, then implementing services, and finally adding advanced traffic management and observability features.

## Tasks

- [x] 1. Set up project structure and Docker Compose foundation
  - Create root project directory structure
  - Create Docker Compose file with network configuration
  - Create Consul server service definition with Connect enabled
  - Add Prometheus, Jaeger, and Grafana service definitions
  - Create shared configuration directory structure
  - _Requirements: 1.1, 1.2, 1.3, 15.1, 15.2_

- [ ] 2. Implement Inventory Service (leaf service, no dependencies)
  - [x] 2.1 Create Spring Boot project for Inventory Service
    - Set up Maven/Gradle project with Spring Boot dependencies
    - Configure application properties (port 8083, service name)
    - Implement health check endpoint
    - _Requirements: 1.1, 1.5_
  
  - [x] 2.2 Implement Inventory data model and in-memory storage
    - Create Inventory entity class (productId, quantity, reserved, available)
    - Implement in-memory repository with thread-safe operations
    - Add sample inventory data initialization
    - _Requirements: 1.1_
  
  - [x] 2.3 Implement Inventory REST API endpoints
    - GET /inventory/:productId - Get stock level
    - POST /inventory/:productId/reserve - Reserve stock
    - POST /inventory/:productId/release - Release stock
    - PUT /inventory/:productId - Update stock level
    - GET /health - Health check
    - _Requirements: 1.1_
  
  - [x] 2.4 Create Consul service registration configuration
    - Create service registration JSON file
    - Configure health check (HTTP, 10s interval, 2s timeout)
    - Add service metadata and tags
    - _Requirements: 2.1, 2.2, 2.5, 8.1, 8.2_
  
  - [x] 2.5 Add Inventory Service to Docker Compose
    - Create Dockerfile for Inventory Service
    - Add service definition with Consul sidecar proxy
    - Configure network and dependencies
    - _Requirements: 1.1, 1.2, 1.4_

- [ ] 3. Implement Product Service
  - [x] 3.1 Create Spring Boot project for Product Service
    - Set up Maven/Gradle project with Spring Boot and HTTP client dependencies
    - Configure application properties (port 8081, service name)
    - Implement health check endpoint
    - _Requirements: 1.1, 1.5_
  
  - [x] 3.2 Implement Product data model and in-memory storage
    - Create Product entity class (id, name, description, price, category)
    - Implement in-memory repository
    - Add sample product data initialization
    - _Requirements: 1.1_
  
  - [x] 3.3 Implement service discovery client for Inventory Service
    - Create HTTP client that connects to Inventory Service via localhost:9003
    - Implement methods to query inventory levels
    - Add error handling for service unavailability
    - _Requirements: 2.2, 2.4_
  
  - [x] 3.4 Implement Product REST API endpoints
    - GET /products - List all products (with stock levels from Inventory)
    - GET /products/:id - Get product by ID (with stock level)
    - POST /products - Create product
    - PUT /products/:id - Update product
    - GET /health - Health check
    - _Requirements: 1.1_
  
  - [x] 3.5 Create Consul service registration configuration
    - Create service registration JSON with upstream to inventory-service (port 9003)
    - Configure health check
    - Add service metadata
    - _Requirements: 2.1, 2.2, 2.5, 8.1, 8.2_
  
  - [x] 3.6 Add Product Service to Docker Compose
    - Create Dockerfile for Product Service
    - Add service definition with Consul sidecar proxy
    - Configure upstream to inventory-service
    - _Requirements: 1.1, 1.2, 1.4_

- [ ] 4. Implement Order Service
  - [x] 4.1 Create Spring Boot project for Order Service
    - Set up Maven/Gradle project with Spring Boot and HTTP client dependencies
    - Configure application properties (port 8082, service name)
    - Implement health check endpoint
    - _Requirements: 1.1, 1.5_
  
  - [x] 4.2 Implement Order data model and in-memory storage
    - Create Order entity class (id, customerId, items, status, totalAmount)
    - Create OrderItem class (productId, quantity, price)
    - Implement in-memory repository
    - _Requirements: 1.1_
  
  - [x] 4.3 Implement service discovery client for Inventory Service
    - Create HTTP client that connects to Inventory Service via localhost:9004
    - Implement methods to reserve and release inventory
    - Add error handling and rollback logic
    - _Requirements: 2.2, 2.4_
  
  - [x] 4.4 Implement Order REST API endpoints
    - POST /orders - Create new order (with inventory reservation)
    - GET /orders/:id - Get order by ID
    - GET /orders - List orders
    - PUT /orders/:id/status - Update order status
    - GET /health - Health check
    - _Requirements: 1.1_
  
  - [x] 4.5 Create Consul service registration configuration
    - Create service registration JSON with upstream to inventory-service (port 9004)
    - Configure health check
    - Add service metadata
    - _Requirements: 2.1, 2.2, 2.5, 8.1, 8.2_
  
  - [x] 4.6 Add Order Service to Docker Compose
    - Create Dockerfile for Order Service
    - Add service definition with Consul sidecar proxy
    - Configure upstream to inventory-service
    - _Requirements: 1.1, 1.2, 1.4_

- [ ] 5. Implement API Gateway Service
  - [x] 5.1 Create Spring Boot project for API Gateway
    - Set up Maven/Gradle project with Spring Boot and HTTP client dependencies
    - Configure application properties (port 8080, service name)
    - Implement health check endpoint
    - _Requirements: 1.1, 1.5_
  
  - [x] 5.2 Implement service discovery clients for Product and Order services
    - Create HTTP client for Product Service via localhost:9001
    - Create HTTP client for Order Service via localhost:9002
    - Add error handling and circuit breaker patterns
    - _Requirements: 2.2, 2.4_
  
  - [x] 5.3 Implement API Gateway REST API endpoints
    - GET /products - Proxy to Product Service
    - GET /products/:id - Proxy to Product Service
    - POST /orders - Proxy to Order Service
    - GET /orders/:id - Proxy to Order Service
    - GET /health - Health check
    - _Requirements: 1.1, 10.2_
  
  - [x] 5.4 Add distributed tracing support
    - Add Jaeger client dependency
    - Configure trace context propagation
    - Add trace ID to all outgoing requests
    - _Requirements: 10.1, 10.2, 10.3_
  
  - [x] 5.5 Create Consul service registration configuration
    - Create service registration JSON with upstreams to product-service (9001) and order-service (9002)
    - Configure health check
    - Add service metadata
    - _Requirements: 2.1, 2.2, 2.5, 8.1, 8.2_
  
  - [x] 5.6 Add API Gateway to Docker Compose
    - Create Dockerfile for API Gateway
    - Add service definition with Consul sidecar proxy
    - Configure upstreams and expose port 8080
    - _Requirements: 1.1, 1.2, 1.4, 15.4_

- [x] 6. Checkpoint - Verify basic service mesh functionality
  - Start all services with docker-compose up
  - Verify all services register with Consul
  - Test API Gateway endpoints
  - Check Consul UI for service health
  - Ensure all tests pass, ask the user if questions arise

- [ ] 7. Configure Service Intentions (Zero-Trust Security)
  - [x] 7.1 Create service intention configurations
    - Create intention: api-gateway → product-service (allow)
    - Create intention: api-gateway → order-service (allow)
    - Create intention: product-service → inventory-service (allow)
    - Create intention: order-service → inventory-service (allow)
    - Create default deny-all intention
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 16.3_
  
  - [x] 7.2 Add intention application script
    - Create shell script to apply all intentions via Consul API
    - Add script to Docker Compose startup sequence
    - _Requirements: 4.1, 4.5_
  
  - [ ]* 7.3 Write integration tests for service intentions
    - Test allowed communication paths work
    - Test denied communication paths return 403
    - Test intention updates apply within 30 seconds
    - _Requirements: 4.1, 4.2, 4.3, 4.5_

- [ ] 8. Implement Traffic Management - Service Router
  - [x] 8.1 Create Product Service v2 variant
    - Copy Product Service implementation
    - Add version tag "v2" to service registration
    - Modify response to include version identifier
    - Add to Docker Compose
    - _Requirements: 5.1, 16.1_
  
  - [x] 8.2 Create service router configuration for Product Service
    - Create router config with header-based routing
    - Route requests with "X-Version: v2" header to product-service-v2
    - Route all other requests to product-service-v1
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 16.4_
  
  - [x] 8.3 Apply service router configuration
    - Create script to apply router config via Consul API
    - Add to startup sequence
    - _Requirements: 5.5_
  
  - [ ]* 8.4 Write integration tests for service routing
    - Test header-based routing to v2
    - Test default routing to v1
    - Test path-based routing scenarios
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

- [ ] 9. Implement Traffic Management - Traffic Splitter
  - [x] 9.1 Create traffic splitter configuration for Product Service
    - Create splitter config with 90% to v1, 10% to v2
    - Configure session affinity
    - _Requirements: 6.1, 6.2, 6.5, 16.1_
  
  - [x] 9.2 Apply traffic splitter configuration
    - Create script to apply splitter config via Consul API
    - Add validation for percentage sum = 100%
    - _Requirements: 6.4_
  
  - [ ]* 9.3 Write integration tests for traffic splitting
    - Test traffic distribution matches configured percentages
    - Test configuration updates don't drop connections
    - Test session affinity when configured
    - _Requirements: 6.1, 6.2, 6.5_

- [ ] 10. Implement Traffic Management - Service Resolver and Failover
  - [x] 10.1 Create service resolver configuration
    - Configure load balancing algorithm (round-robin)
    - Define service subsets (v1, v2)
    - Configure connection timeout
    - _Requirements: 12.1, 12.2, 12.3_
  
  - [x] 10.2 Add failover configuration
    - Configure failover from v1 to v2
    - Set failover timeout to 5 seconds
    - Configure automatic failback with delay
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 16.2_
  
  - [x] 10.3 Apply service resolver configuration
    - Create script to apply resolver config via Consul API
    - Add to startup sequence
    - _Requirements: 7.5, 12.5_
  
  - [ ]* 10.4 Write integration tests for failover
    - Test failover when primary service fails health checks
    - Test failover occurs within 5 seconds
    - Test automatic failback after recovery
    - Test 503 response when all targets unavailable
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_

- [ ] 11. Configure Observability - Metrics Collection
  - [x] 11.1 Configure Envoy proxies to expose Prometheus metrics
    - Update sidecar proxy configurations to expose metrics on port 9102
    - Enable request rate, latency, and error rate metrics
    - _Requirements: 9.1, 9.3_
  
  - [x] 11.2 Configure Prometheus scraping
    - Create Prometheus configuration file
    - Add scrape configs for all service proxies
    - Set scrape interval to 15 seconds
    - _Requirements: 9.2, 9.5_
  
  - [x] 11.3 Create Grafana dashboards
    - Create dashboard for service mesh overview
    - Create dashboard for individual service metrics
    - Add panels for request rate, latency percentiles, error rate
    - _Requirements: 9.1, 9.3_
  
  - [ ]* 11.4 Write integration tests for metrics collection
    - Test metrics are exposed by all proxies
    - Test Prometheus successfully scrapes metrics
    - Test metrics collection doesn't impact service operation
    - _Requirements: 9.1, 9.2, 9.4_

- [ ] 12. Configure Observability - Distributed Tracing
  - [x] 12.1 Configure Jaeger tracing in all services
    - Add Jaeger client libraries to all services
    - Configure trace sampling (100% for demo)
    - Configure Jaeger agent endpoint
    - _Requirements: 10.3, 10.4_
  
  - [x] 12.2 Implement trace context propagation
    - Update HTTP clients to propagate trace headers (B3, Jaeger)
    - Ensure trace IDs flow through all service calls
    - _Requirements: 10.1, 10.2_
  
  - [x] 12.3 Configure Envoy proxies for tracing
    - Enable trace header propagation in Envoy configs
    - Configure Jaeger collector endpoint
    - _Requirements: 10.1, 10.3_
  
  - [ ]* 12.4 Write integration tests for distributed tracing
    - Test trace context propagates across services
    - Test API Gateway initiates traces with unique IDs
    - Test complete request traces are captured
    - Test trace visualization in Jaeger UI
    - _Requirements: 10.1, 10.2, 10.3, 10.5_

- [ ] 13. Configure Observability - Centralized Logging
  - [x] 13.1 Configure Docker Compose logging
    - Set up log driver for centralized collection
    - Configure log retention (24 hours minimum)
    - _Requirements: 11.2, 11.5_
  
  - [x] 13.2 Configure Envoy proxy logging
    - Enable connection attempt logging
    - Enable authorization decision logging
    - Configure log levels
    - _Requirements: 11.1, 11.4_
  
  - [x] 13.3 Add trace ID correlation to logs
    - Update all services to include trace IDs in log entries
    - Configure structured logging format
    - _Requirements: 11.3_
  
  - [ ]* 13.4 Write integration tests for logging
    - Test logs include trace IDs
    - Test authorization decisions are logged
    - Test configurable log levels work
    - _Requirements: 11.1, 11.3, 11.4_

- [x] 14. Checkpoint - Verify complete service mesh functionality
  - Test all traffic management features (routing, splitting, failover)
  - Verify metrics collection in Prometheus and Grafana
  - Verify distributed tracing in Jaeger
  - Test service intentions enforcement
  - Ensure all tests pass, ask the user if questions arise

- [ ] 15. Create Documentation and Diagrams
  - [x] 15.1 Create comprehensive README.md
    - Add project overview and learning objectives
    - List prerequisites (Docker, Docker Compose, Java, Maven)
    - Add quick start instructions
    - Include troubleshooting section
    - Explain production-ready practices demonstrated
    - _Requirements: 17.1, 17.2, 17.3, 17.4, 17.5_
  
  - [x] 15.2 Create architecture documentation
    - Add Mermaid diagram for overall system architecture
    - Add Mermaid diagram for service communication flows
    - Add Mermaid diagram for security policy enforcement
    - Explain each Consul Connect concept with examples
    - _Requirements: 13.1, 13.2, 13.3, 13.4_
  
  - [x] 15.3 Create configuration examples documentation
    - Document service intention examples
    - Document service router examples
    - Document traffic splitter examples
    - Document service resolver examples
    - Document health check examples
    - _Requirements: 14.1, 14.2, 14.3, 14.4, 14.5_
  
  - [x] 15.4 Create practical scenarios documentation
    - Document canary deployment scenario with step-by-step instructions
    - Document circuit breaker and failover scenario
    - Document service-to-service authorization scenario
    - Document request routing scenario
    - Document end-to-end tracing scenario
    - _Requirements: 16.1, 16.2, 16.3, 16.4, 16.5_
  
  - [x] 15.5 Add setup and teardown scripts
    - Create setup.sh script with prerequisite validation
    - Create teardown.sh script for clean resource removal
    - Add usage instructions to README
    - _Requirements: 15.3, 15.5_

- [ ] 16. Final Integration and Polish
  - [ ] 16.1 Create end-to-end integration test suite
    - Test complete order flow (API Gateway → Order → Inventory)
    - Test complete product query flow (API Gateway → Product → Inventory)
    - Test service mesh resilience (service failures, network issues)
    - _Requirements: 16.5_
  
  - [x] 16.2 Optimize Docker Compose configuration
    - Add resource limits for all services
    - Optimize startup ordering with health checks
    - Add restart policies
    - _Requirements: 15.2_
  
  - [x] 16.3 Add monitoring and alerting examples
    - Create example Prometheus alert rules
    - Document how to set up alerting
    - _Requirements: 8.5, 9.5_
  
  - [x] 16.4 Final documentation review and polish
    - Review all documentation for clarity and completeness
    - Add screenshots of Consul UI, Grafana dashboards, Jaeger traces
    - Verify all links and references work
    - _Requirements: 13.5, 17.1_

- [x] 17. Final Checkpoint - Complete system validation
  - Run complete end-to-end test suite
  - Verify all documentation is accurate and complete
  - Test setup and teardown scripts
  - Validate all learning objectives are demonstrated
  - Ensure all tests pass, ask the user if questions arise

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Services are implemented in dependency order (Inventory → Product/Order → API Gateway)
- Checkpoints ensure incremental validation at key milestones
- All services use Java with Spring Boot for consistency
- Docker Compose orchestrates the entire service mesh
- Consul Connect provides mTLS, service discovery, and traffic management
- Full observability stack included (Prometheus, Jaeger, Grafana)
