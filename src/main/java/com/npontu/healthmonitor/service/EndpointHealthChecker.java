
package com.npontu.healthmonitor.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;

import org.springframework.stereotype.Component;

import com.npontu.healthmonitor.model.HealthStatus;
import com.npontu.healthmonitor.model.ServiceHealth;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;

@Component
public class EndpointHealthChecker {

    private final HttpClient httpClient;
    private final Duration requestTimeout;

    public EndpointHealthChecker(
            HttpClient httpClient,
            @Value("${health.check.timemout:3s}") Duration requestTimeout
            ) {
        this.httpClient = httpClient;
        this.requestTimeout = requestTimeout;
    }

    public ServiceHealth check(String name, String url)
            throws IOException, InterruptedException {

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(requestTimeout)
                .GET()
                .build();

            long startTime = System.nanoTime();

            try {
                HttpResponse<Void> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.discarding()
                        );

            long responseTimeMs = (System.nanoTime() - startTime) / 1_000_000;

            int statusCode = response.statusCode();

            if (statusCode >= 200 && statusCode < 300) {
                return new ServiceHealth(
                        name,
                        url,
                        HealthStatus.UP,
                        responseTimeMs,
                        null
                );
            }

            return new ServiceHealth(
                    name,
                    url,
                    HealthStatus.DOWN,
                    responseTimeMs,
                    "HTTP status " + statusCode
            );

        } catch (HttpTimeoutException exception) {

            long responseTimeMs = (System.nanoTime() - startTime) / 1_000_000;

            return new ServiceHealth(
                    name,
                    url,
                    HealthStatus.DOWN,
                    responseTimeMs,
                    "Request timed out"
            );

        } catch (IOException exception) {

            long responseTimeMs = (System.nanoTime() - startTime) / 1_000_000;

            return new ServiceHealth(
                    name,
                    url,
                    HealthStatus.DOWN,
                    responseTimeMs,
                    "Connection or network failure"
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw exception;
        }
    }
}
