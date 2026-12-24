package com.npontu.healthmonitor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.npontu.healthmonitor.model.HealthStatus;
import com.npontu.healthmonitor.model.ServiceHealth;

import java.time.Duration;

class EndpointHealthCheckerTest {

    private HttpServer server;
    private EndpointHealthChecker checker;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(
                new InetSocketAddress("localhost", 0),
                0
        );

        server.start();

        baseUrl = "http://localhost:" +
                server.getAddress().getPort();

        checker = new EndpointHealthChecker(
                HttpClient.newHttpClient(),
                Duration.ofSeconds(3)
        );
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void configureResponse(int statusCode) {
        server.createContext("/health", exchange -> {
            exchange.sendResponseHeaders(statusCode, -1);
            exchange.close();
        });
    }
    
    private void configureDelayedResponse(long delayMs) {
        server.createContext("/health", exchange -> {

            try {
                Thread.sleep(delayMs);

                exchange.sendResponseHeaders(200, -1);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();

            } catch (IOException exception) {
                // perhaps the client may have timeut and closed the connection

            } finally {
                exchange.close();
            }
        });
    }

    @Test
    void shouldReturnUpWhenEndpointReturns200() throws Exception {
        configureResponse(200);

        ServiceHealth result = checker.check(
                "Payment Service",
                baseUrl + "/health"
        );

        assertEquals("Payment Service", result.name());
        assertEquals(baseUrl + "/health", result.url());
        assertEquals(HealthStatus.UP, result.status());
        assertTrue(result.responseTimeMs() >= 0);
    }

    @Test
    void shouldReturnUpWhenEndpointReturns201() throws Exception {
        configureResponse(201);

        ServiceHealth result = checker.check(
                "Payment Service",
                baseUrl + "/health"
        );

        assertEquals(HealthStatus.UP, result.status());
    }

    @Test
    void shouldReturnDownWhenEndpointReturns404() throws Exception {
        configureResponse(404);

        ServiceHealth result = checker.check(
                "Payment Service",
                baseUrl + "/health"
        );

        assertEquals(HealthStatus.DOWN, result.status());
    }

    @Test
    void shouldReturnDownWhenEndpointReturns503() throws Exception {
        configureResponse(503);

        ServiceHealth result = checker.check(
                "Payment Service",
                baseUrl + "/health"
        );

        assertEquals(HealthStatus.DOWN, result.status());
    }

    @Test
    void shouldReturnDownWhenEndpointTimesOut() throws Exception {
        configureDelayedResponse(600);

        EndpointHealthChecker timeoutChecker =
                new EndpointHealthChecker(
                        HttpClient.newHttpClient(),
                        Duration.ofMillis(100)
                    );

        ServiceHealth result = timeoutChecker.check(
                "Payment Service",
                baseUrl + "/health"
        );

        assertEquals(HealthStatus.DOWN, result.status());
        assertEquals("Request timed out", result.failureReason());
        assertTrue(result.responseTimeMs() >= 0);
    }

    @Test
    void shouldReturnDownWhenConnectionFails() throws Exception {
        server.stop(0);
        server = null;

        ServiceHealth result = checker.check(
                "Payment Service",
                baseUrl + "/health"
        );

        assertEquals(HealthStatus.DOWN, result.status());
        assertEquals(
                "Connection or network failure",
                result.failureReason()
           );
        assertTrue(result.responseTimeMs() >= 0);
    }
}
