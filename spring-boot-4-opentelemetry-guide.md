# Spring Boot 4 OpenTelemetry: A Comprehensive Guide

![Spring Boot OpenTelemetry Architecture](https://opentelemetry.io/img/logo/opentelemetry-horizontal-color.png)

## Table of Contents
1. [Introduction](#introduction)
2. [Project Overview](#project-overview)
3. [Architecture](#architecture)
4. [Implementation Details](#implementation-details)
   - [Dependencies](#dependencies)
   - [Configuration](#configuration)
   - [Tracing](#tracing)
   - [Metrics](#metrics)
   - [Logging](#logging)
5. [Running the Application](#running-the-application)
6. [Visualizing Telemetry Data](#visualizing-telemetry-data)
7. [Best Practices](#best-practices)
8. [Conclusion](#conclusion)

## Introduction

In this guide, we'll explore how to implement distributed tracing, metrics, and logging in a Spring Boot 4 application using OpenTelemetry. This project demonstrates a complete observability setup with minimal configuration.

## Project Overview

This project is a simple RESTful API for managing items with built-in observability features. It includes:

- **Spring Boot 4** as the application framework
- **OpenTelemetry** for distributed tracing and metrics
- **H2 in-memory database** for data persistence
- **Actuator** for application monitoring
- **Docker Compose** for containerization

## Architecture

```mermaid
graph TD
    A[Client] -->|HTTP Request| B[Spring Boot App]
    B --> C[OpenTelemetry SDK]
    C --> D[OTLP Exporter]
    D --> E[Observability Backend]
    B --> F[H2 Database]
    E --> G[Visualization Dashboard]
```

## Implementation Details

### Dependencies

The project uses the following key dependencies:

```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- OpenTelemetry -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-opentelemetry</artifactId>
    </dependency>
    
    <!-- Logging with OpenTelemetry -->
    <dependency>
        <groupId>io.opentelemetry.instrumentation</groupId>
        <artifactId>opentelemetry-logback-appender-1.0</artifactId>
        <version>2.22.0-alpha</version>
    </dependency>
    
    <!-- Actuator for Metrics -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>
```

### Configuration

The application is configured using `application.yaml`:

```yaml
spring:
  application:
    name: otel
  datasource:
    url: jdbc:h2:mem:otel;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    
management:
  endpoints:
    web:
      exposure:
        include: "*"
  tracing:
    sampling:
      probability: 1.0
  otlp:
    metrics:
      export:
        url: http://localhost:4318/v1/metrics
  opentelemetry:
    tracing:
      export:
        otlp:
          endpoint: http://localhost:4318/v1/traces
    logging:
      pattern:
        console: '%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] [${spring.application.name:}, %X{traceId}, %X{spanId}] %-5p %c{1} - %m%n'
```

### OpenTelemetry Configuration

The `OpenTelemetryConfiguration` class sets up various metrics and tracing components:

```java
@Configuration(proxyBeanMethods = false)
public class OpenTelemetryConfiguration {

    @Bean
    OpenTelemetryServerRequestObservationConvention openTelemetryServerRequestObservationConvention() {
        return new OpenTelemetryServerRequestObservationConvention();
    }

    @Bean
    OpenTelemetryJvmCpuMeterConventions openTelemetryJvmCpuMeterConventions() {
        return new OpenTelemetryJvmCpuMeterConventions(Tags.empty());
    }

    @Bean
    JvmMemoryMetrics jvmMemoryMetrics() {
        return new JvmMemoryMetrics(
            List.of(), 
            new OpenTelemetryJvmMemoryMeterConventions(Tags.empty())
        );
    }
    
    // Additional metrics configurations...
}
```

### Controller Implementation

The `ItemController` demonstrates how to use OpenTelemetry with REST endpoints:

```java
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@Slf4j
public class ItemController {
    private final ItemService itemService;

    @GetMapping
    public List<Item> getAllItems() {
        log.info("Fetching all items from controller");
        return itemService.getAllItems();
    }
    
    // Additional endpoints...
}
```

## Running the Application

1. **Prerequisites**:
   - Java 21+
   - Docker and Docker Compose

2. **Start the observability backend** (e.g., Jaeger, Prometheus, Grafana):
   ```bash
   docker-compose up -d
   ```

3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the application**:
   - API: http://localhost:8080/api/items
   - H2 Console: http://localhost:8080/h2
   - Actuator Endpoints: http://localhost:8080/actuator

## Visualizing Telemetry Data

### Traces
Traces can be visualized using Jaeger or any other OpenTelemetry-compatible backend:

1. **Jaeger UI**: http://localhost:16686
   - View distributed traces
   - Analyze request flows
   - Identify performance bottlenecks

### Metrics
Metrics are exported to Prometheus and can be visualized in Grafana:

1. **Prometheus**: http://localhost:9090
2. **Grafana**: http://localhost:3000
   - Pre-built dashboards for JVM metrics
   - Custom dashboards for application metrics

### Logs
Logs are enriched with trace context and can be correlated with traces:

```
2023-12-15 18:30:45.123 [http-nio-8080-exec-1] [otel, 4bf92f3578b34da6a3ce929d0e0e4736, 00f067aa0ba902b7] INFO  c.e.o.controller.ItemController - Fetching all items from controller
```

## Best Practices

1. **Context Propagation**:
   - Ensure trace context is propagated across service boundaries
   - Use the `@WithSpan` annotation for custom spans

2. **Sampling**:
   - Adjust sampling rate based on environment (e.g., 100% in dev, 10% in production)
   ```yaml
   management.tracing.sampling.probability: 0.1
   ```

3. **Log Correlation**:
   - Include trace and span IDs in logs for correlation
   - Use MDC (Mapped Diagnostic Context) for custom log fields

4. **Resource Attributes**:
   - Add service name, version, and environment information
   ```java
   @Bean
   public OpenTelemetry openTelemetry() {
       Resource resource = Resource.getDefault()
           .merge(Resource.create(
               Attributes.of(
                   ResourceAttributes.SERVICE_NAME, "item-service",
                   ResourceAttributes.SERVICE_VERSION, "1.0.0",
                   ResourceAttributes.DEPLOYMENT_ENVIRONMENT, "production"
               )
           ));
       // Configure OpenTelemetry with resource
   }
   ```

## Conclusion

This guide demonstrated how to implement comprehensive observability in a Spring Boot 4 application using OpenTelemetry. By following these patterns, you can gain deep insights into your application's behavior, performance characteristics, and error conditions.

### Next Steps

1. Add custom metrics for business-specific KPIs
2. Implement distributed tracing across microservices
3. Set up alerting based on metrics and logs
4. Create custom dashboards for your specific use case

## References

- [OpenTelemetry Documentation](https://opentelemetry.io/docs/)
- [Spring Boot Observability](https://spring.io/guides/gs/actuator-service/)
- [Micrometer Documentation](https://micrometer.io/docs/)

---

*This guide was generated based on the Spring Boot 4 OpenTelemetry project.*
