package com.npontu.healthmonitor.model;

public record ServiceHealth(
        String name,
        String url,
        HealthStatus status,
        long responseTimeMs,
        String failureReason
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

        if (status == HealthStatus.UP && failureReason != null) {
            throw new IllegalArgumentException("Healthy service must not have a failure reason");
        }

        if (status == HealthStatus.DOWN && (failureReason == null || failureReason.isBlank())) {
            throw new IllegalArgumentException("Unhealthy service must have a failure reason");
        }
    }
}
