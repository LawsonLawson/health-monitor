
package com.npontu.healthmonitor.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.stereotype.Component;

import com.npontu.healthmonitor.model.HealthStatus;
import com.npontu.healthmonitor.model.ServiceHealth;

@Component
public class EndpointHealthChecker {

    private final HttpClient httpClient;

    public EndpointHealthChecker(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public ServiceHealth check(String name, String url)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        long startTime = System.nanoTime();

        HttpResponse<Void> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.discarding()
        );

        long endTime = System.nanoTime();

        long responseTimeMs = (endTime - startTime) / 1_000_000;

        int statusCode = response.statusCode();

        HealthStatus status;

        if (statusCode >= 200 && statusCode < 300) {
            status = HealthStatus.UP;
        } else {
            status = HealthStatus.DOWN;
        }

        return new ServiceHealth(
                name,
                url,
                status,
                responseTimeMs
        );
    }
}
