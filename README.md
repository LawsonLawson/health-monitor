# Health Monitor

A Java and Spring Boot application that monitors the availability of configured
HTTP services and exposes their health status through a REST API.

## Technology Stack

- Java 21
- Spring Boot 4.2.1
- Maven
- Spring Web MVC
- JUnit 5
- Mockito

## Project Structure

```text
src/
├── main/
│   ├── java/com/npontu/healthmonitor/
│   │   └── HealthMonitorApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/npontu/healthmonitor/
        └── HealthMonitorApplicationTests.java
```

## Prerequisites

- Java 21 or later
- Git

## Build and Verify

Run the following command to compile the application and execute its tests:

```bash
./mvnw clean verify
```

## Run the Application

Start the application using:

```bash
./mvnw spring-boot:run
```
