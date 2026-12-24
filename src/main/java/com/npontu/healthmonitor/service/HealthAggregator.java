package com.npontu.healthmonitor.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.npontu.healthmonitor.model.HealthResponse;
import com.npontu.healthmonitor.model.HealthStatus;
import com.npontu.healthmonitor.model.ServiceHealth;

@Service
public class HealthAggregator {

    public HealthResponse aggregate(List<ServiceHealth> services) {

        if (services == null || services.isEmpty()) {
            throw new IllegalArgumentException(
                    "Services list must not be null or empty"
            );
        }

        int healthyServices = 0;
        int unhealthyServices = 0;

        for (ServiceHealth service : services) {

            if (service == null) {
                throw new IllegalArgumentException(
                        "Services list must not contain null elements"
                );
            }

            if (service.status() == HealthStatus.UP) {
                healthyServices++;
            } else if (service.status() == HealthStatus.DOWN) {
                unhealthyServices++;
            }
        }

        HealthStatus overallStatus;

        if (healthyServices == services.size()) {
            overallStatus = HealthStatus.UP;
        } else if (unhealthyServices == services.size()) {
            overallStatus = HealthStatus.DOWN;
        } else {
            overallStatus = HealthStatus.DEGRADED;
        }

        return new HealthResponse(
                overallStatus,
                services.size(),
                healthyServices,
                unhealthyServices,
                services
        );
    }
}
