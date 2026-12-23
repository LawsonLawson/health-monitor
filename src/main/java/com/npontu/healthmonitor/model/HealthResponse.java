package com.npontu.healthmonitor.model;

import java.util.List;

public record HealthResponse(
        HealthStatus status,
        int totalServices,
        int healthyServices,
        int unhealthyServices,
        List<ServiceHealth> services
) {

    public HealthResponse {
        if (status == null) {
            throw new IllegalArgumentException("Overall health status must not be null");
        }

        if (services == null) {
            throw new IllegalArgumentException("Services list must not be null");
        }

        services = List.copyOf(services);

        if (services.isEmpty()) {
            throw new IllegalArgumentException("Services list must not be empty");
        }

        if (totalServices < 0 || healthyServices < 0 || unhealthyServices < 0) {
            throw new IllegalArgumentException("Service counts must not be negative");
        }

        if (totalServices != services.size()) {
            throw new IllegalArgumentException("Total services must match the services list size");
        }

        if ((long) totalServices != (long) healthyServices + unhealthyServices) {
            throw new IllegalArgumentException("Total services must equal healthy plus unhealthy services");
        }

        long actualHealthy = services.stream().filter(service -> service.status() == HealthStatus.UP).count();

        long actualUnhealthy = services.stream().filter(service -> service.status() == HealthStatus.DOWN).count();

        if (actualHealthy != healthyServices || actualUnhealthy != unhealthyServices) {
            throw new IllegalArgumentException("Service counts do not match individual service statuses");
        }

        HealthStatus expectedStatus;

        if (actualHealthy == totalServices) {
            expectedStatus = HealthStatus.UP;
        } else if (actualUnhealthy == totalServices) {
            expectedStatus = HealthStatus.DOWN;
        } else {
            expectedStatus = HealthStatus.DEGRADED;
        }

        if (status != expectedStatus) {
            throw new IllegalArgumentException("Overall health status does not match individual service statuses");
        }
    }
}
