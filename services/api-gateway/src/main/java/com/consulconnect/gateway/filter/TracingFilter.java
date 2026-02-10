package com.consulconnect.gateway.filter;

import io.jaegertracing.internal.JaegerTracer;
import io.opentracing.Scope;
import io.opentracing.Span;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class TracingFilter implements Filter {

    private final JaegerTracer tracer;

    public TracingFilter(JaegerTracer tracer) {
        this.tracer = tracer;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        // Start a new span for this request
        Span span = tracer.buildSpan(httpRequest.getMethod() + " " + httpRequest.getRequestURI())
                .withTag("http.method", httpRequest.getMethod())
                .withTag("http.url", httpRequest.getRequestURI())
                .withTag("component", "api-gateway")
                .start();

        try (Scope scope = tracer.scopeManager().activate(span)) {
            // Add trace ID to request attributes for logging
            String traceId = span.context().toTraceId();
            request.setAttribute("traceId", traceId);
            
            chain.doFilter(request, response);
        } finally {
            span.finish();
        }
    }
}
