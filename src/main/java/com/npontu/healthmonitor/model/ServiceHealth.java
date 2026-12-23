package com.npontu.healthmonitor.model;

public record ServiceHealth(
        String name,
        String url,
        HealthStatus status,
        long responseTimeMs
) {
    public ServiceHealth {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Service name must not be blank");
        }

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Service URL must not be blank");
        }

        if (status == null) {
            throw new IllegalArgumentException("Service status must not be null");
        }

        if (status == HealthStatus.DEGRADED) {
            throw new IllegalArgumentException("Individual service status cannot be DEGRADED");
        }

        if (responseTimeMs < 0) {
            throw new IllegalArgumentException("Response time must not be negative");
        }
    }
}
