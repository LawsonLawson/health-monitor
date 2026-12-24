package com.npontu.healthmonitor.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "health")
public record HealthProperties(
        List<MonitoredService> services
) {
    public HealthProperties {
        services = List.copyOf(services);

        if (services.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one service must be configured"
            );
        }
    }
}
