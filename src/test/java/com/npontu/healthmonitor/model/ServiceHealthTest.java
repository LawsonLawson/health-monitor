package com.npontu.healthmonitor.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ServiceHealthTest {

    @Test
    void shouldCreateValidHealthyService() {
        ServiceHealth service = new ServiceHealth(
                "Payment Service",
                "http://localhost:8081/health",
                HealthStatus.UP,
                120,
                null
        );

        assertEquals("Payment Service", service.name());
        assertEquals(HealthStatus.UP, service.status());
        assertEquals(120, service.responseTimeMs());
        assertNull(service.failureReason());
    }

    @Test
    void shouldCreateValidUnhealthyService() {
        ServiceHealth service = new ServiceHealth(
                "Payment Service",
                "http://localhost:8081/health",
                HealthStatus.DOWN,
                3000,
                "Request timed out"
        );

        assertEquals(HealthStatus.DOWN, service.status());
        assertEquals("Request timed out", service.failureReason());
    }

    @Test
    void shouldRejectBlankServiceName() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        " ",
                        "http://localhost:8081/health",
                        HealthStatus.UP,
                        120,
                        null
                )
        );
    }

    @Test
    void shouldRejectBlankServiceUrl() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        " ",
                        HealthStatus.UP,
                        120,
                        null
                )
        );
    }

    @Test
    void shouldRejectNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081/health",
                        null,
                        120,
                        null
                )
        );
    }

    @Test
    void shouldRejectDegradedIndividualServiceStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081/health",
                        HealthStatus.DEGRADED,
                        120,
                        null
                )
        );
    }

    @Test
    void shouldRejectNegativeResponseTime() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081/health",
                        HealthStatus.UP,
                        -1,
                        null
                )
        );
    }

    @Test
    void shouldRejectHealthyServiceWithFailureReason() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081/health",
                        HealthStatus.UP,
                        120,
                        "Request timed out"
                )
        );
    }

    @Test
    void shouldRejectUnhealthyServiceWithNullFailureReason() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081/health",
                        HealthStatus.DOWN,
                        3000,
                        null
                )
        );
    }

    @Test
    void shouldRejectUnhealthyServiceWithBlankFailureReason() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081/health",
                        HealthStatus.DOWN,
                        3000,
                        " "
                )
        );
    }
}
