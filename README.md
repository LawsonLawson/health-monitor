# Health Monitor

A Java and Spring Boot application that monitors the availability of
configured HTTP services and exposes their individual and overall health
status through a REST API.
The application is designed to monitor three or more configurable HTTP
endpoints, identify service failures, measure response times, and provide
a consolidated health report.

## Features

- Monitor multiple configurable HTTP services.
- Perform HTTP GET health checks.
- Apply configurable request timeouts.
- Identify successful HTTP responses and service failures.
- Distinguish between connection failures, request timeouts, and unsuccessful
HTTP status codes.
- Measure the response time of each health check.
- Aggregate individual service results into an overall health status.
- Expose health information through a REST endpoint.
- Return appropriate HTTP status codes based on overall system health.
- Include automated unit and integration tests.

## Technology Stack

- Java 21
- Spring Boot 4.2.1
- Spring Web MVC
- Java HTTP Client
- Maven
- JUnit 5
- Mockito
- MockMvc

### Main Components

- HealthController : Exposes the REST endpoint and coordinates health checks.
- EndpointHealthChecker : Sends HTTP requests to monitored services and
- evaluates their responses.
- HealthAggregator : Combines individual service results into an overall
health status.
- HealthProperties : Loads health-monitoring configuration from application
properties.
- MonitoredService : Represents an individual service configuration.
- ServiceHealth : Represents the health result of an individual service.
- HealthResponse : Represents the aggregated health report.
- HealthStatus : Defines the possible health states: `UP`, `DEGRADED`,
and DOWN.

## Prerequisites

- Java Development Kit (JDK) 21 or later.
- Git.
- A terminal or command-line interface.

The project includes Maven Wrapper, so save yourself the trouble of installing
Maven separately.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/LawsonLawson/health-monitor.git
```

### 2. Navigate into the project

```bash
cd health-monitor
```

### 3. Build and verify the application

```bash
./mvnw clean verify
```

This command compiles the application, executes the automated tests, and
packages the application.

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The application starts on port `8080` by default.

## Configuration

The application uses `src/main/resources/application.properties` to configure
the health checks.

Example configuration:

```properties
spring.application.name=health-monitor

# Timeout applied to individual health-check requests
health.check.timeout=3s

# Authentication Service
health.services[0].name=Authentication Service
health.services[0].url=http://localhost:8081/health

# Payment Service
health.services[1].name=Payment Service
health.services[1].url=http://localhost:8082/health

# Notification Service
health.services[2].name=Notification Service
health.services[2].url=http://localhost:8083/health
```

### Configuration Properties

Services can be configured by adding more indexed entries under
`health.services`.

**Note:** The configured localhost URLs are example endpoints. The application
does not include the authentication, payment, or notification services
themselves. Configure URLs that point to actual reachable health endpoints
when deploying or testing against real services.

## API Documentation

### Check Overall System Health

**Endpoint:** `GET /health`

**Base URL:** `http://localhost:8080`

Example request:

```bash
curl -i http://localhost:8080/health
```

The endpoint checks every configured service and returns an aggregated
health report.

### Response Structure

Example response when all services are healthy:

```json
{
  "status": "UP",
  "totalServices": 3,
  "healthyServices": 3,
  "unhealthyServices": 0,
  "services": [
    {
      "name": "Authentication Service",
      "url": "http://localhost:8081/health",
      "status": "UP",
      "responseTimeMs": 25,
      "failureReason": null
    },
    {
      "name": "Payment Service",
      "url": "http://localhost:8082/health",
      "status": "UP",
      "responseTimeMs": 32,
      "failureReason": null
    },
    {
      "name": "Notification Service",
      "url": "http://localhost:8083/health",
      "status": "UP",
      "responseTimeMs": 18,
      "failureReason": null
    }
  ]
}
```

### Health Status Definitions

The application supports three overall health states:

- UP : All monitored services are healthy.
- DEGRADED : At least one service is healthy and at least one service is
unhealthy.
- DOWN : All monitored services are unhealthy.

For individual services, the status is either `UP` or `DOWN`.

A service is considered healthy when its endpoint returns an HTTP status code
in the `2xx` range.

Non-`2xx` responses, connection failures, and request timeouts are treated
as unhealthy results.

### HTTP Status Codes

- 200 OK : All monitored services are healthy (`UP`).
- 503 Service Unavailable : The overall status is `DEGRADED` or `DOWN`.

The HTTP response status allows external monitoring systems and infrastructure
tools to identify whether the monitored system is fully healthy.

## Error Handling

The health checker handles common failures:

- **HTTP errors:** Non-`2xx` responses are recorded as `DOWN`, with the
returned HTTP status code as the failure reason.
- **Request timeouts:** Requests exceeding the configured timeout are recorded
as `DOWN`.
- **Connection and network failures:** I/O failures are recorded as `DOWN`.
- **Thread interruption:** The interrupted status is restored and the
interruption is propagated rather than being silently treated as an ordinary
service failure.

A failed health check does not prevent the controller from checking the
remaining services when the failure is handled as a normal health result.

## Running Tests

Execute the complete test suite:

```bash
./mvnw clean verify
```

The tests cover:

- Health response model validation.
- Individual service health model validation.
- HTTP endpoint checking and failure handling.
- Health status aggregation.
- REST controller integration and HTTP response codes.
- Spring application context initialization.

The controller tests use mocked health checks, allowing the HTTP endpoint to
be tested without requiring the monitored services to be running.

## Production Monitoring Analysis

### 1. What happens when one monitored service goes down?

The health checker records the affected service as `DOWN` and includes a
failure reason.

The remaining configured services are still checked.

The aggregator then calculates the overall health status:

- If all services are healthy, the overall status is `UP`.
- If some services are healthy and others are unhealthy, the overall status is
`DEGRADED`.
- If all services are unhealthy, the overall status is `DOWN`.

For example, if the payment service becomes unavailable while authentication
and notification remain healthy, the overall status becomes `DEGRADED`.

The API returns HTTP `503 Service Unavailable` to communicate that the
monitored system is not fully healthy.

### 2. How would I detect failures in production?

A production deployment should combine health checks, metrics, logging, and
alerting.

**Health checks**

An external monitoring system should periodically request the `/health`
endpoint and evaluate its HTTP response and returned JSON.

The monitoring interval should be configurable and appropriate for the
criticality of the application.

**Metrics**

Useful metrics to collect include:

- Individual service availability.
- Overall system health.
- Health-check response times.
- Number of consecutive failures.
- Service error rates.
- Service uptime and availability percentages.

The current implementation exposes individual service status and response time
through its JSON response. Additional historical metrics would require
integration with a metrics or monitoring system.

**Logging**

Structured logs should record:

- Service name.
- Endpoint being checked.
- Health-check result.
- Response time.
- Failure reason.
- Timestamp of the check.

These logs would help engineers investigate recurring failures and identify
patterns.

**Alerting**

Alerts should be generated when a service remains unhealthy beyond an agreed
threshold.

A production alerting strategy should distinguish between temporary failures
and sustained outages to reduce unnecessary alerts.

Critical service failures should notify the appropriate engineering or
operations team.


### 3. Recommended Production Tools

Prometheus : Collect and store time-series metrics.
Grafana : Visualize metrics through dashboards.
Alertmanager : Manage and route monitoring alerts.
OpenTelemetry : Collect and export telemetry data.

## Limitations

The current implementation is intentionally lightweight.

- It performs health checks when `/health` is requested rather than scheduling
checks continuously in the background.
- Health checks are performed sequentially.
- It does not persist historical health information.
- It does not include built-in dashboards or alerting.
- It does not automatically recover or restart unhealthy services.

These are potential areas I thought of for future development.

## App DEMO

- TERMINAL
![Spring App Test Screenshot in Terminal](./demoRef/AppHealthCheckerDemo-Terminal.png)


- BROWSER
![Spring App Screenshot Test in Browser](./demoRef/AppHealthCheckerDemo-Browswer.png)


## Mockup Service DEMO

- TERMINAL
![Mock Service Test Screenshot in Terminal](./demoRef/MockHealthCheckerDemo-Terminal.png)


- BROWSER 
![Mock Service Test Screenshot in Browswer](./demoRef/MockHealthCheckerDemo-Browser.png)



## Author

**Lawson Israel Pascal**

GitHub: [LawsonLawson](https://github.com/LawsonLawson)
