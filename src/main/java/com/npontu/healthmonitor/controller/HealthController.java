package com.npontu.healthmonitor.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.npontu.healthmonitor.config.HealthProperties;
import com.npontu.healthmonitor.config.MonitoredService;
import com.npontu.healthmonitor.model.HealthResponse;
import com.npontu.healthmonitor.model.HealthStatus;
import com.npontu.healthmonitor.model.ServiceHealth;
import com.npontu.healthmonitor.service.EndpointHealthChecker;
import com.npontu.healthmonitor.service.HealthAggregator;

@RestController
@RequestMapping("/health")
public class HealthController {

    private final EndpointHealthChecker healthChecker;
    private final HealthAggregator healthAggregator;
    private final HealthProperties healthProperties;

    public HealthController(
            EndpointHealthChecker healthChecker,
            HealthAggregator healthAggregator,
            HealthProperties healthProperties
    ) {
        this.healthChecker = healthChecker;
        this.healthAggregator = healthAggregator;
        this.healthProperties = healthProperties;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> checkHealth()
            throws InterruptedException {

        List<ServiceHealth> results = new ArrayList<>();

        for (MonitoredService service : healthProperties.services()) {
            ServiceHealth result = healthChecker.check(
                    service.name(),
                    service.url()
            );

            results.add(result);
        }

        HealthResponse response = healthAggregator.aggregate(results);

        HttpStatus httpStatus = response.status() == HealthStatus.UP
                ? HttpStatus.OK
                : HttpStatus.SERVICE_UNAVAILABLE;

        return ResponseEntity.status(httpStatus).body(response);
    }
}
