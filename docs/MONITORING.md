# Monitoring and Alerting Guide

This document explains how to set up monitoring and alerting for the Consul Connect service mesh.

## Overview

The monitoring stack includes:
- **Prometheus**: Metrics collection and alerting
- **Grafana**: Visualization and dashboards
- **Jaeger**: Distributed tracing
- **Consul**: Service health monitoring

## Metrics Collection

### Prometheus Configuration

Prometheus scrapes metrics from:
1. Consul Server (port 8500)
2. Envoy Sidecar Proxies (port 9102)
3. Application Services (actuator endpoints)

Scrape interval: 15 seconds

### Available Metrics

**Envoy Proxy Metrics:**
- `envoy_http_downstream_rq_total` - Total requests
- `envoy_http_downstream_rq_xx` - Requests by status code
- `envoy_http_downstream_rq_time` - Request latency histogram
- `envoy_http_downstream_cx_active` - Active connections
- `envoy_cluster_upstream_cx_connect_fail` - Upstream connection failures

**Application Metrics:**
- `jvm_memory_used_bytes` - JVM memory usage
- `jvm_threads_live` - Active threads
- `http_server_requests_seconds` - Request duration

**Consul Metrics:**
- `consul_health_service_query` - Service health queries
- `consul_raft_leader` - Raft leader status

## Dashboards

### Service Mesh Overview Dashboard

Access: http://localhost:3000

**Panels:**
1. Request Rate by Service
2. Error Rate (5xx responses)
3. P95 Latency
4. Active Connections

### Creating Custom Dashboards

1. Open Grafana: http://localhost:3000
2. Login: admin/admin
3. Click "+" → "Dashboard"
4. Add Panel
5. Select Prometheus datasource
6. Enter PromQL query

**Example Queries:**

Request rate:
```promql
rate(envoy_http_downstream_rq_total[5m])
```

Error rate:
```promql
rate(envoy_http_downstream_rq_xx{envoy_response_code_class="5"}[5m])
```

P95 latency:
```promql
histogram_quantile(0.95, rate(envoy_http_downstream_rq_time_bucket[5m]))
```

## Alerting

### Alert Rules

Alerts are defined in `config/prometheus/alerts.yml`:

1. **HighErrorRate**: Error rate > 5% for 2 minutes
2. **HighLatency**: P95 latency > 1000ms for 5 minutes
3. **ServiceDown**: Service unreachable for 1 minute
4. **HighConnectionCount**: > 100 active connections for 5 minutes
5. **ConsulServerDown**: Consul unreachable for 30 seconds
6. **CertificateExpiringSoon**: Certificate expires in < 7 days
7. **RequestRateSpike**: Request rate 2x normal for 5 minutes
8. **HighMemoryUsage**: Memory usage > 90% for 5 minutes
9. **UpstreamConnectionFailures**: Connection failures detected

### Viewing Alerts

**In Prometheus:**
```
http://localhost:9090/alerts
```

**In Grafana:**
1. Go to Alerting → Alert Rules
2. View active alerts
3. Configure notification channels

### Setting Up Alertmanager

To receive alert notifications, configure Alertmanager:

1. Create `config/prometheus/alertmanager.yml`:

```yaml
global:
  resolve_timeout: 5m

route:
  group_by: ['alertname', 'cluster']
  group_wait: 10s
  group_interval: 10s
  repeat_interval: 12h
  receiver: 'email'

receivers:
  - name: 'email'
    email_configs:
      - to: 'alerts@example.com'
        from: 'prometheus@example.com'
        smarthost: 'smtp.example.com:587'
        auth_username: 'prometheus'
        auth_password: 'password'
```

2. Add to docker-compose.yml:

```yaml
alertmanager:
  image: prom/alertmanager:latest
  ports:
    - "9093:9093"
  volumes:
    - ./config/prometheus/alertmanager.yml:/etc/alertmanager/alertmanager.yml
  networks:
    - consul-mesh
```

3. Update Prometheus config:

```yaml
alerting:
  alertmanagers:
    - static_configs:
        - targets: ['alertmanager:9093']
```

### Notification Channels

**Slack Integration:**
```yaml
receivers:
  - name: 'slack'
    slack_configs:
      - api_url: 'https://hooks.slack.com/services/YOUR/WEBHOOK/URL'
        channel: '#alerts'
        title: 'Service Mesh Alert'
```

**PagerDuty Integration:**
```yaml
receivers:
  - name: 'pagerduty'
    pagerduty_configs:
      - service_key: 'YOUR_SERVICE_KEY'
```

**Webhook Integration:**
```yaml
receivers:
  - name: 'webhook'
    webhook_configs:
      - url: 'http://your-webhook-endpoint.com/alert'
```

## Distributed Tracing

### Jaeger UI

Access: http://localhost:16686

**Features:**
- Search traces by service, operation, tags
- View service dependency graph
- Analyze trace timelines
- Compare traces

### Trace Analysis

**Finding Slow Requests:**
1. Select service: `api-gateway`
2. Set min duration: `100ms`
3. Click "Find Traces"
4. Analyze spans to identify bottlenecks

**Identifying Errors:**
1. Add tag filter: `error=true`
2. View error traces
3. Check error messages in span logs

### Trace Sampling

Current configuration: 100% sampling (demo only)

For production, adjust sampling rate:

```yaml
jaeger:
  sampler-type: probabilistic
  sampler-param: 0.1  # 10% sampling
```

## Health Monitoring

### Consul Health Checks

View in Consul UI: http://localhost:8500

**Health Check Types:**
1. HTTP checks (every 10s)
2. TCP checks
3. Script checks
4. TTL checks

**Health States:**
- **Passing**: Service is healthy
- **Warning**: Service degraded
- **Critical**: Service failed

### Service Health API

```bash
# Check all services
curl http://localhost:8500/v1/health/state/any

# Check specific service
curl http://localhost:8500/v1/health/service/product-service

# Check only passing services
curl http://localhost:8500/v1/health/service/product-service?passing
```

## Performance Monitoring

### Key Metrics to Monitor

1. **Request Rate**
   - Normal: 10-100 req/s
   - Alert: Sudden spikes or drops

2. **Error Rate**
   - Normal: < 1%
   - Warning: 1-5%
   - Critical: > 5%

3. **Latency**
   - P50: < 100ms
   - P95: < 500ms
   - P99: < 1000ms

4. **Resource Usage**
   - CPU: < 70%
   - Memory: < 80%
   - Disk: < 85%

### Capacity Planning

Monitor trends over time:
- Request rate growth
- Resource utilization
- Error patterns
- Latency trends

## Troubleshooting with Monitoring

### High Error Rate

1. Check Grafana error rate panel
2. View error logs: `docker-compose logs [service]`
3. Search Jaeger for error traces
4. Check Consul for unhealthy services

### High Latency

1. Identify slow service in Grafana
2. Find slow traces in Jaeger
3. Analyze span durations
4. Check for:
   - Database queries
   - External API calls
   - Network issues

### Service Unavailable

1. Check Consul health status
2. View service logs
3. Check resource usage
4. Verify network connectivity

### Memory Leaks

1. Monitor JVM memory metrics
2. Check for increasing trend
3. Analyze heap dumps
4. Review application logs

## Best Practices

1. **Set Appropriate Thresholds**
   - Based on baseline metrics
   - Account for traffic patterns
   - Adjust for business hours

2. **Alert Fatigue Prevention**
   - Use appropriate severity levels
   - Set reasonable durations
   - Group related alerts

3. **Regular Review**
   - Review alert rules monthly
   - Update thresholds as needed
   - Remove obsolete alerts

4. **Documentation**
   - Document alert meanings
   - Provide runbooks
   - Include escalation paths

5. **Testing**
   - Test alert rules
   - Verify notification delivery
   - Practice incident response

## Monitoring Checklist

- [ ] Prometheus scraping all targets
- [ ] Grafana dashboards configured
- [ ] Alert rules defined
- [ ] Notification channels set up
- [ ] Health checks configured
- [ ] Tracing enabled
- [ ] Log aggregation working
- [ ] Runbooks documented
- [ ] Team trained on tools
- [ ] Regular review scheduled

## Additional Resources

- [Prometheus Documentation](https://prometheus.io/docs)
- [Grafana Documentation](https://grafana.com/docs)
- [Jaeger Documentation](https://www.jaegertracing.io/docs)
- [Consul Monitoring](https://www.consul.io/docs/agent/telemetry)

---

Effective monitoring is essential for maintaining a healthy service mesh. Regular review and adjustment of monitoring configurations ensures optimal system performance.
