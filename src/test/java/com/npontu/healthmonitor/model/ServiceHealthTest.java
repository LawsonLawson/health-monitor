package com.npontu.healthmonitor.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceHealthTest {

    @Test
    void shouldCreateServiceHealthWithValidValues() {
        assertDoesNotThrow(() -> new ServiceHealth(
                "Payment Service",
                "http://localhost:8081",
                HealthStatus.UP,
                120
        ));
    }

    @Test
    void shouldRejectBlankServiceName() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "",
                        "http://localhost:8081",
                        HealthStatus.UP,
                        120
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
                        120
                )
        );
    }

    @Test
    void shouldRejectNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081",
                        null,
                        120
                )
        );
    }

    @Test
    void shouldRejectDegradedStatusForIndividualService() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081",
                        HealthStatus.DEGRADED,
                        120
                )
        );
    }

    @Test
    void shouldRejectNegativeResponseTime() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServiceHealth(
                        "Payment Service",
                        "http://localhost:8081",
                        HealthStatus.UP,
                        -10
                )
        );
    }
}
