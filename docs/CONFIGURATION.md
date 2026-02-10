# Configuration Examples

This document provides detailed examples of Consul Connect configurations used in this project.

## Table of Contents

- [Service Registration](#service-registration)
- [Service Intentions](#service-intentions)
- [Service Router](#service-router)
- [Traffic Splitter](#traffic-splitter)
- [Service Resolver](#service-resolver)
- [Health Checks](#health-checks)

## Service Registration

### Basic Service Registration

```json
{
  "service": {
    "name": "inventory-service",
    "id": "inventory-service-1",
    "port": 8083,
    "tags": ["v1", "inventory", "backend"],
    "meta": {
      "version": "1.0.0",
      "environment": "development"
    },
    "connect": {
      "sidecar_service": {
        "port": 21000,
        "proxy": {
          "config": {
            "envoy_prometheus_bind_addr": "0.0.0.0:9102"
          }
        }
      }
    },
    "checks": [
      {
        "id": "inventory-health",
        "name": "Inventory Service Health Check",
        "http": "http://inventory-service:8083/health",
        "interval": "10s",
        "timeout": "2s",
        "deregister_critical_service_after": "30s"
      }
    ]
  }
}
```

**Key Elements:**
- `name`: Service name for discovery
- `id`: Unique instance identifier
- `port`: Application port
- `tags`: Metadata for filtering and routing
- `connect.sidecar_service`: Envoy proxy configuration
- `checks`: Health check definitions

### Service with Upstreams

```json
{
  "service": {
    "name": "product-service",
    "id": "product-service-1",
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

**Upstream Configuration:**
- `destination_name`: Target service name
- `local_bind_port`: Local port for connecting to upstream
- Application connects to `localhost:9003` → routed to inventory-service via mTLS

## Service Intentions

### Allow Intention

```json
{
  "SourceName": "api-gateway",
  "DestinationName": "product-service",
  "Action": "allow",
  "Description": "Allow API Gateway to communicate with Product Service",
  "Meta": {
    "created_by": "consul-connect-demo",
    "purpose": "Enable product catalog queries from gateway"
  }
}
```

**Usage:**
```bash
curl -X PUT http://localhost:8500/v1/connect/intentions/exact \
  -d @api-gateway-to-product.json
```

### Deny Intention

```json
{
  "SourceName": "order-service",
  "DestinationName": "product-service",
  "Action": "deny",
  "Description": "Prevent Order Service from directly accessing Product Service"
}
```

### Wildcard Intention (Default Deny)

```json
{
  "SourceName": "*",
  "DestinationName": "*",
  "Action": "deny",
  "Description": "Default deny-all policy for zero-trust security"
}
```

**Best Practices:**
- Apply specific allow rules first
- Use wildcard deny as fallback
- Document purpose in metadata
- Review intentions regularly

## Service Router

### Header-Based Routing

```json
{
  "Kind": "service-router",
  "Name": "product-service",
  "Routes": [
    {
      "Match": {
        "HTTP": {
          "Header": [
            {
              "Name": "X-Version",
              "Exact": "v2"
            }
          ]
        }
      },
      "Destination": {
        "Service": "product-service",
        "ServiceSubset": "v2"
      }
    },
    {
      "Match": {
        "HTTP": {
          "PathPrefix": "/products"
        }
      },
      "Destination": {
        "Service": "product-service",
        "ServiceSubset": "v1"
      }
    }
  ]
}
```

**Testing:**
```bash
# Route to v2
curl -H "X-Version: v2" http://localhost:8080/products

# Route to v1 (default)
curl http://localhost:8080/products
```

### Path-Based Routing

```json
{
  "Kind": "service-router",
  "Name": "api-gateway",
  "Routes": [
    {
      "Match": {
        "HTTP": {
          "PathPrefix": "/api/v2"
        }
      },
      "Destination": {
        "Service": "api-gateway",
        "ServiceSubset": "v2",
        "PrefixRewrite": "/api"
      }
    }
  ]
}
```

### Query Parameter Routing

```json
{
  "Kind": "service-router",
  "Name": "product-service",
  "Routes": [
    {
      "Match": {
        "HTTP": {
          "QueryParam": [
            {
              "Name": "beta",
              "Present": true
            }
          ]
        }
      },
      "Destination": {
        "ServiceSubset": "beta"
      }
    }
  ]
}
```

## Traffic Splitter

### Percentage-Based Split (Canary Deployment)

```json
{
  "Kind": "service-splitter",
  "Name": "product-service",
  "Splits": [
    {
      "Weight": 90,
      "ServiceSubset": "v1"
    },
    {
      "Weight": 10,
      "ServiceSubset": "v2"
    }
  ]
}
```

**Canary Rollout Strategy:**
1. Start: 100% v1, 0% v2
2. Initial: 95% v1, 5% v2
3. Gradual: 90% v1, 10% v2
4. Confident: 75% v1, 25% v2
5. Final: 50% v1, 50% v2
6. Complete: 0% v1, 100% v2

### Multi-Version Split

```json
{
  "Kind": "service-splitter",
  "Name": "product-service",
  "Splits": [
    {
      "Weight": 80,
      "ServiceSubset": "stable"
    },
    {
      "Weight": 15,
      "ServiceSubset": "canary"
    },
    {
      "Weight": 5,
      "ServiceSubset": "experimental"
    }
  ]
}
```

**Validation:**
- Sum of weights must equal 100
- Minimum weight: 0.01 (0.01%)
- Maximum splits: 10 per service

## Service Resolver

### Basic Resolver with Load Balancing

```json
{
  "Kind": "service-resolver",
  "Name": "product-service",
  "DefaultSubset": "v1",
  "Subsets": {
    "v1": {
      "Filter": "Service.Tags contains \"v1\""
    },
    "v2": {
      "Filter": "Service.Tags contains \"v2\""
    }
  },
  "LoadBalancer": {
    "Policy": "round_robin"
  },
  "ConnectTimeout": "5s"
}
```

**Load Balancing Policies:**
- `round_robin`: Distribute evenly across instances
- `least_request`: Route to instance with fewest active requests
- `random`: Random selection

### Resolver with Failover

```json
{
  "Kind": "service-resolver",
  "Name": "product-service",
  "DefaultSubset": "v1",
  "Subsets": {
    "v1": {
      "Filter": "Service.Tags contains \"v1\""
    },
    "v2": {
      "Filter": "Service.Tags contains \"v2\""
    }
  },
  "Failover": {
    "v1": {
      "ServiceSubset": "v2"
    }
  },
  "ConnectTimeout": "5s"
}
```

**Failover Behavior:**
1. Primary subset (v1) fails health checks
2. Wait for ConnectTimeout (5s)
3. Automatically failover to v2
4. Return to v1 when healthy

### Multi-Datacenter Failover

```json
{
  "Kind": "service-resolver",
  "Name": "product-service",
  "Failover": {
    "*": {
      "Datacenters": ["dc2", "dc3"]
    }
  }
}
```

### Least Request Load Balancing

```json
{
  "Kind": "service-resolver",
  "Name": "product-service",
  "LoadBalancer": {
    "Policy": "least_request",
    "LeastRequestConfig": {
      "ChoiceCount": 2
    }
  }
}
```

## Health Checks

### HTTP Health Check

```json
{
  "id": "product-health",
  "name": "Product Service Health Check",
  "http": "http://product-service:8081/health",
  "interval": "10s",
  "timeout": "2s",
  "deregister_critical_service_after": "30s"
}
```

**Parameters:**
- `interval`: How often to check (10s)
- `timeout`: Max time to wait for response (2s)
- `deregister_critical_service_after`: Remove after critical for 30s

### TCP Health Check

```json
{
  "id": "database-health",
  "name": "Database TCP Check",
  "tcp": "database:5432",
  "interval": "10s",
  "timeout": "2s"
}
```

### Script Health Check

```json
{
  "id": "custom-health",
  "name": "Custom Script Check",
  "args": ["/usr/local/bin/check-health.sh"],
  "interval": "30s",
  "timeout": "5s"
}
```

### TTL Health Check

```json
{
  "id": "app-ttl",
  "name": "Application TTL Check",
  "ttl": "30s",
  "deregister_critical_service_after": "90s"
}
```

**Application must update:**
```bash
# Mark as passing
curl -X PUT http://localhost:8500/v1/agent/check/pass/app-ttl

# Mark as failing
curl -X PUT http://localhost:8500/v1/agent/check/fail/app-ttl
```

## Configuration Application

### Apply Service Router

```bash
curl -X PUT http://localhost:8500/v1/config \
  -d @service-router-product.json
```

### Apply Traffic Splitter

```bash
curl -X PUT http://localhost:8500/v1/config \
  -d @service-splitter-product.json
```

### Apply Service Resolver

```bash
curl -X PUT http://localhost:8500/v1/config \
  -d @service-resolver-product.json
```

### View Current Configuration

```bash
# Get service router
curl http://localhost:8500/v1/config/service-router/product-service

# Get traffic splitter
curl http://localhost:8500/v1/config/service-splitter/product-service

# Get service resolver
curl http://localhost:8500/v1/config/service-resolver/product-service
```

### Delete Configuration

```bash
curl -X DELETE http://localhost:8500/v1/config/service-router/product-service
```

## Configuration Precedence

When multiple configurations exist, Consul applies them in this order:

1. **Service Resolver** - Defines subsets and load balancing
2. **Service Splitter** - Splits traffic across subsets
3. **Service Router** - Routes based on request attributes
4. **Service Defaults** - Default protocol and settings

**Example Flow:**
```
Request → Router (header match) → Splitter (90/10) → Resolver (load balance) → Instance
```

## Best Practices

1. **Service Registration**
   - Use descriptive service names
   - Include version in tags
   - Set appropriate health check intervals

2. **Service Intentions**
   - Start with deny-all default
   - Add specific allow rules
   - Document purpose in metadata

3. **Traffic Management**
   - Test configurations in staging first
   - Gradual rollout for traffic splits
   - Monitor metrics during changes

4. **Health Checks**
   - Use HTTP checks for web services
   - Set reasonable timeouts
   - Implement proper health endpoints

5. **Failover**
   - Configure backup subsets
   - Set appropriate timeouts
   - Test failover scenarios

---

For more examples, see the `config/` directory in this project.
