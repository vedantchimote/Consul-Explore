# Practical Scenarios

This document provides step-by-step guides for common service mesh scenarios.

## Table of Contents

- [Scenario 1: Canary Deployment](#scenario-1-canary-deployment)
- [Scenario 2: Circuit Breaker and Failover](#scenario-2-circuit-breaker-and-failover)
- [Scenario 3: Service-to-Service Authorization](#scenario-3-service-to-service-authorization)
- [Scenario 4: Request Routing](#scenario-4-request-routing)
- [Scenario 5: End-to-End Tracing](#scenario-5-end-to-end-tracing)

## Scenario 1: Canary Deployment

**Goal**: Gradually roll out a new version of Product Service with traffic splitting.

### Step 1: Deploy v2 Alongside v1

Both versions are already running in docker-compose:
- `product-service` (v1) - 90% traffic
- `product-service-v2` (v2) - 10% traffic

### Step 2: Verify Both Versions Are Healthy

```bash
# Check Consul UI
open http://localhost:8500/ui/dc1/services/product-service

# Or via API
curl http://localhost:8500/v1/health/service/product-service
```

You should see two instances with different tags (v1 and v2).

### Step 3: Apply Traffic Splitter Configuration

```bash
chmod +x scripts/apply-traffic-config.sh
./scripts/apply-traffic-config.sh
```

This applies:
- Service Resolver (defines v1 and v2 subsets)
- Traffic Splitter (90% v1, 10% v2)

### Step 4: Test Traffic Distribution

```bash
# Make 20 requests and observe version distribution
for i in {1..20}; do
  curl -s http://localhost:8080/products | grep -o "X-Service-Version: [^\"]*" || echo "v1"
done
```

Expected: ~18 requests to v1, ~2 requests to v2

### Step 5: Gradually Increase v2 Traffic

Edit `config/consul/traffic/service-splitter-product.json`:

```json
{
  "Kind": "service-splitter",
  "Name": "product-service",
  "Splits": [
    {
      "Weight": 50,
      "ServiceSubset": "v1"
    },
    {
      "Weight": 50,
      "ServiceSubset": "v2"
    }
  ]
}
```

Apply the change:
```bash
curl -X PUT http://localhost:8500/v1/config \
  -d @config/consul/traffic/service-splitter-product.json
```

### Step 6: Monitor Metrics

```bash
# Open Grafana
open http://localhost:3000

# View service mesh dashboard
# Compare error rates and latency between v1 and v2
```

### Step 7: Complete Rollout or Rollback

**Complete Rollout (100% v2):**
```json
{
  "Splits": [
    {"Weight": 0, "ServiceSubset": "v1"},
    {"Weight": 100, "ServiceSubset": "v2"}
  ]
}
```

**Rollback (100% v1):**
```json
{
  "Splits": [
    {"Weight": 100, "ServiceSubset": "v1"},
    {"Weight": 0, "ServiceSubset": "v2"}
  ]
}
```

## Scenario 2: Circuit Breaker and Failover

**Goal**: Demonstrate automatic failover when primary service fails.

### Step 1: Verify Failover Configuration

Check `config/consul/traffic/service-resolver-product.json`:

```json
{
  "Failover": {
    "v1": {
      "ServiceSubset": "v2"
    }
  }
}
```

This configures v1 to failover to v2 when unhealthy.

### Step 2: Test Normal Operation

```bash
# All requests should succeed
curl http://localhost:8080/products
```

### Step 3: Simulate v1 Failure

```bash
# Stop product-service v1
docker-compose stop product-service

# Wait for health checks to fail (10-20 seconds)
sleep 20
```

### Step 4: Verify Automatic Failover

```bash
# Requests should still succeed (routed to v2)
curl http://localhost:8080/products

# Check Consul UI - v1 should be marked unhealthy
open http://localhost:8500/ui/dc1/services/product-service
```

### Step 5: Monitor Failover in Grafana

```bash
open http://localhost:3000

# Observe:
# - Request success rate remains high
# - Traffic shifts to v2
# - No 503 errors
```

### Step 6: Restore v1

```bash
# Restart product-service v1
docker-compose start product-service

# Wait for health checks to pass
sleep 20

# Traffic automatically returns to v1
curl http://localhost:8080/products
```

### Step 7: View Failover Logs

```bash
# Check Envoy proxy logs
docker-compose logs api-gateway-sidecar | grep -i failover

# Check application logs
docker-compose logs product-service
```

## Scenario 3: Service-to-Service Authorization

**Goal**: Enforce zero-trust security with service intentions.

### Step 1: View Current Intentions

```bash
# Open Consul UI
open http://localhost:8500/ui/dc1/intentions

# Or via API
curl http://localhost:8500/v1/connect/intentions
```

### Step 2: Test Allowed Communication

```bash
# This should work (api-gateway → product-service is allowed)
curl http://localhost:8080/products
```

### Step 3: Create Deny Intention

Create `config/consul/intentions/test-deny.json`:

```json
{
  "SourceName": "api-gateway",
  "DestinationName": "product-service",
  "Action": "deny",
  "Description": "Test deny intention"
}
```

Apply it:
```bash
curl -X PUT http://localhost:8500/v1/connect/intentions/exact \
  -d @config/consul/intentions/test-deny.json
```

### Step 4: Verify Communication Blocked

```bash
# This should now fail with connection error
curl http://localhost:8080/products

# Expected: Connection refused or timeout
```

### Step 5: Check Envoy Logs

```bash
# View authorization denial
docker-compose logs product-sidecar | grep -i "RBAC: access denied"
```

### Step 6: Restore Allow Intention

```bash
# Reapply allow intention
curl -X PUT http://localhost:8500/v1/connect/intentions/exact \
  -d @config/consul/intentions/api-gateway-to-product.json

# Wait 5-10 seconds for propagation
sleep 10

# Communication restored
curl http://localhost:8080/products
```

### Step 7: Test Unauthorized Path

Try to access inventory directly (not allowed):

```bash
# This should fail - no intention for api-gateway → inventory-service
curl http://localhost:8080/inventory/prod-001
```

## Scenario 4: Request Routing

**Goal**: Route requests based on headers for A/B testing.

### Step 1: Apply Service Router

The router is already configured in `config/consul/traffic/service-router-product.json`.

Apply it:
```bash
./scripts/apply-traffic-config.sh
```

### Step 2: Test Header-Based Routing

```bash
# Route to v2 with header
curl -H "X-Version: v2" http://localhost:8080/products

# Default routing (v1)
curl http://localhost:8080/products
```

### Step 3: Implement A/B Testing

Create a test script:

```bash
#!/bin/bash
# test-ab.sh

echo "Testing A/B routing..."

# Group A (control) - no header
echo "Group A (v1):"
for i in {1..5}; do
  curl -s http://localhost:8080/products | head -1
done

# Group B (variant) - with header
echo "Group B (v2):"
for i in {1..5}; do
  curl -s -H "X-Version: v2" http://localhost:8080/products | head -1
done
```

Run it:
```bash
chmod +x test-ab.sh
./test-ab.sh
```

### Step 4: Add User-Based Routing

Modify the router to route based on user ID:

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
              "Name": "X-User-ID",
              "Regex": "^(beta-user-.*|test-user-.*)$"
            }
          ]
        }
      },
      "Destination": {
        "ServiceSubset": "v2"
      }
    }
  ]
}
```

Test:
```bash
# Beta users get v2
curl -H "X-User-ID: beta-user-123" http://localhost:8080/products

# Regular users get v1
curl -H "X-User-ID: user-456" http://localhost:8080/products
```

### Step 5: Monitor A/B Test Results

```bash
# View metrics in Grafana
open http://localhost:3000

# Compare:
# - Conversion rates
# - Error rates
# - Response times
# Between v1 and v2
```

## Scenario 5: End-to-End Tracing

**Goal**: Trace a request through all services to identify bottlenecks.

### Step 1: Generate Test Traffic

```bash
# Create an order (touches all services)
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-001",
    "items": [
      {"productId": "prod-001", "quantity": 2, "price": 1299.99},
      {"productId": "prod-002", "quantity": 1, "price": 29.99}
    ]
  }'
```

### Step 2: Open Jaeger UI

```bash
open http://localhost:16686
```

### Step 3: Search for Traces

1. Select service: `api-gateway`
2. Select operation: `POST /orders`
3. Click "Find Traces"

### Step 4: Analyze Trace

Click on a trace to see:

```
api-gateway (50ms)
  ├─ order-service (40ms)
  │   ├─ inventory-service reserve prod-001 (10ms)
  │   └─ inventory-service reserve prod-002 (8ms)
  └─ Total: 50ms
```

### Step 5: Identify Bottlenecks

Look for:
- **Long spans**: Services taking too long
- **Many spans**: Too many service calls
- **Errors**: Failed operations (red spans)

### Step 6: Trace Product Query

```bash
# Query products (includes inventory lookup)
curl http://localhost:8080/products
```

Expected trace:
```
api-gateway (30ms)
  └─ product-service (25ms)
      └─ inventory-service (15ms) × 5 products
```

### Step 7: Compare Traces

1. Find slow trace (>100ms)
2. Find fast trace (<50ms)
3. Compare spans to identify differences

### Step 8: Correlate with Logs

Each log entry includes trace ID:

```bash
# Get trace ID from Jaeger
TRACE_ID="abc123..."

# Search logs for that trace
docker-compose logs | grep $TRACE_ID
```

### Step 9: View Service Dependencies

In Jaeger UI:
1. Click "System Architecture" tab
2. View service dependency graph
3. Identify critical paths

### Step 10: Set Up Alerts

Based on trace analysis, set up alerts for:
- P95 latency > 200ms
- Error rate > 1%
- Dependency failures

## Additional Scenarios

### Scenario 6: Blue-Green Deployment

1. Deploy green environment (v2)
2. Test green environment
3. Switch 100% traffic to green
4. Keep blue (v1) for quick rollback

### Scenario 7: Rate Limiting

Configure Envoy rate limits:
```json
{
  "rate_limits": {
    "requests_per_second": 100
  }
}
```

### Scenario 8: Retry Logic

Configure automatic retries:
```json
{
  "retry_policy": {
    "num_retries": 3,
    "retry_on": "5xx"
  }
}
```

### Scenario 9: Timeout Configuration

Set request timeouts:
```json
{
  "ConnectTimeout": "5s",
  "RequestTimeout": "10s"
}
```

### Scenario 10: Multi-Region Failover

Configure datacenter failover:
```json
{
  "Failover": {
    "*": {
      "Datacenters": ["dc2", "dc3"]
    }
  }
}
```

## Troubleshooting Scenarios

### Scenario: Service Not Registering

**Symptoms**: Service doesn't appear in Consul

**Steps**:
1. Check service logs: `docker-compose logs service-name`
2. Verify Consul connectivity: `curl http://localhost:8500/v1/status/leader`
3. Check service registration JSON syntax
4. Verify network connectivity

### Scenario: mTLS Connection Failures

**Symptoms**: "TLS handshake failed" errors

**Steps**:
1. Check certificate validity in Consul
2. Verify sidecar proxy is running
3. Check Envoy logs for certificate errors
4. Restart sidecar proxy

### Scenario: Intention Not Working

**Symptoms**: Traffic still blocked/allowed incorrectly

**Steps**:
1. Wait 30 seconds for propagation
2. Check intention order (specific before wildcard)
3. Verify source/destination names match exactly
4. Check Envoy logs for RBAC decisions

---

These scenarios demonstrate real-world service mesh patterns and provide hands-on experience with Consul Connect features.
