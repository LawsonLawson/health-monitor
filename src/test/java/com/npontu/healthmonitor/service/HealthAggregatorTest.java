package com.npontu.healthmonitor.service;

import com.npontu.healthmonitor.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HealthAggregatorTest {

    private final HealthAggregator aggregator = new HealthAggregator();

    private ServiceHealth up(String name) {
        return new ServiceHealth(
                name,
                "http://localhost:8081/health",
                HealthStatus.UP,
                100,
                null
        );
    }

    private ServiceHealth down(String name) {
        return new ServiceHealth(
                name,
                "http://localhost:8082/health",
                HealthStatus.DOWN,
                100,
                "Connection or network failure"
        );
    }

    @Test
    void shouldReturnUpWhenAllServicesAreHealthy() {
        HealthResponse result = aggregator.aggregate(List.of(
                up("Authentication"),
                up("Payment"),
                up("Notification")
        ));

        assertEquals(HealthStatus.UP, result.status());
        assertEquals(3, result.totalServices());
        assertEquals(3, result.healthyServices());
        assertEquals(0, result.unhealthyServices());
    }

    @Test
    void shouldReturnDegradedWhenSomeServicesAreDown() {
        HealthResponse result = aggregator.aggregate(List.of(
                up("Authentication"),
                down("Payment"),
                up("Notification")
        ));

        assertEquals(HealthStatus.DEGRADED, result.status());
        assertEquals(3, result.totalServices());
        assertEquals(2, result.healthyServices());
        assertEquals(1, result.unhealthyServices());
    }

    @Test
    void shouldReturnDownWhenAllServicesAreDown() {
        HealthResponse result = aggregator.aggregate(List.of(
                down("Authentication"),
                down("Payment"),
                down("Notification")
        ));

        assertEquals(HealthStatus.DOWN, result.status());
        assertEquals(0, result.healthyServices());
        assertEquals(3, result.unhealthyServices());
    }

    @Test
    void shouldRejectEmptyServicesList() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aggregator.aggregate(List.of())
        );
    }

    @Test
    void shouldRejectNullServicesList() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aggregator.aggregate(null)
        );
    }
}
