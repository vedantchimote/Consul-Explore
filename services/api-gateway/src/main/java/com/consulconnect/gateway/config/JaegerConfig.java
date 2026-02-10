package com.consulconnect.gateway.config;

import io.jaegertracing.Configuration;
import io.jaegertracing.internal.JaegerTracer;
import io.jaegertracing.internal.samplers.ConstSampler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration
public class JaegerConfig {

    @Value("${jaeger.service-name}")
    private String serviceName;

    @Value("${jaeger.agent-host}")
    private String agentHost;

    @Value("${jaeger.agent-port}")
    private int agentPort;

    @Bean
    public JaegerTracer jaegerTracer() {
        Configuration.SamplerConfiguration samplerConfig = Configuration.SamplerConfiguration.fromEnv()
                .withType(ConstSampler.TYPE)
                .withParam(1);

        Configuration.ReporterConfiguration reporterConfig = Configuration.ReporterConfiguration.fromEnv()
                .withLogSpans(true)
                .withSender(
                        Configuration.SenderConfiguration.fromEnv()
                                .withAgentHost(agentHost)
                                .withAgentPort(agentPort)
                );

        Configuration config = new Configuration(serviceName)
                .withSampler(samplerConfig)
                .withReporter(reporterConfig);

        return config.getTracer();
    }
}
