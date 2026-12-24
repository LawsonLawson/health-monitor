package com.npontu.healthmonitor.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HealthResponseTest {

    private final ServiceHealth authentication = new ServiceHealth(
            "Authentication",
            "http://localhost:8081",
            HealthStatus.UP,
            100,
            null
    );

    private final ServiceHealth payment = new ServiceHealth(
            "Payment",
            "http://localhost:8082",
            HealthStatus.DOWN,
            200,
            "HTTP status 503"
    );

    private final ServiceHealth notification = new ServiceHealth(
            "Notification",
            "http://localhost:8083",
            HealthStatus.UP,
            150,
            null
    );

    @Test
    void shouldCreateValidDegradedHealthResponse() {
        assertDoesNotThrow(() -> new HealthResponse(
                HealthStatus.DEGRADED,
                3,
                2,
                1,
                List.of(authentication, payment, notification)
        ));
    }

    @Test
    void shouldRejectNullOverallStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new HealthResponse(
                        null,
                        3,
                        2,
                        1,
                        List.of(authentication, payment, notification)
                )
        );
    }

    @Test
    void shouldRejectNullServicesList() {
        assertThrows(IllegalArgumentException.class, () ->
                new HealthResponse(
                        HealthStatus.DEGRADED,
                        3,
                        2,
                        1,
                        null
                )
        );
    }

    @Test
    void shouldRejectEmptyServicesList() {
        assertThrows(IllegalArgumentException.class, () ->
                new HealthResponse(
                        HealthStatus.UP,
                        0,
                        0,
                        0,
                        List.of()
                )
        );
    }

    @Test
    void shouldRejectNegativeServiceCounts() {
        assertThrows(IllegalArgumentException.class, () ->
                new HealthResponse(
                        HealthStatus.DEGRADED,
                        3,
                        -1,
                        4,
                        List.of(authentication, payment, notification)
                )
        );
    }

    @Test
    void shouldRejectTotalThatDoesNotMatchServicesListSize() {
        assertThrows(IllegalArgumentException.class, () ->
                new HealthResponse(
                        HealthStatus.DEGRADED,
                        2,
                        2,
                        1,
                        List.of(authentication, payment, notification)
                )
        );
    }

    @Test
    void shouldRejectInconsistentHealthyAndUnhealthyCounts() {
        assertThrows(IllegalArgumentException.class, () ->
                new HealthResponse(
                        HealthStatus.DEGRADED,
                        3,
                        1,
                        2,
                        List.of(authentication, payment, notification)
                )
        );
    }

    @Test
    void shouldRejectIncorrectOverallStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new HealthResponse(
                        HealthStatus.UP,
                        3,
                        2,
                        1,
                        List.of(authentication, payment, notification)
                )
        );
    }

    @Test
    void shouldMakeServicesListUnmodifiable() {
        List<ServiceHealth> mutableServices = new ArrayList<>(
                List.of(authentication, payment, notification)
        );

        HealthResponse response = new HealthResponse(
                HealthStatus.DEGRADED,
                3,
                2,
                1,
                mutableServices
        );

        mutableServices.clear();

        assertEquals(3, response.services().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> response.services().clear()
        );
    }
}
