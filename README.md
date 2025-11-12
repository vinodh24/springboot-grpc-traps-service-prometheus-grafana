# springboot-grpc-traps-service-prometheus-grafana

A Spring Boot service that exposes gRPC endpoints (traps) and Spring Boot Actuator metrics exposed in a Prometheus-friendly format. This repository includes examples and guidance to run the service locally, and run a monitoring stack (Prometheus + Grafana) via Docker Compose.

## Quick overview
- The application exposes Actuator endpoints under `/actuator`.
- Prometheus scrape endpoint is available at `/actuator/prometheus`.
- The sample logs show the embedded Tomcat started on port `8081` and Actuator base path `/actuator`. Adjust ports if your application properties differ.

Common endpoints (assuming app runs on localhost:8081)
- http://localhost:8081/actuator — lists all actuator endpoints
- http://localhost:8081/actuator/health — health status
- http://localhost:8081/actuator/metrics — list of available metrics
- http://localhost:8081/actuator/prometheus — Prometheus metrics scrape endpoint

## Project structure (high level)
- src/ — application source (controllers, gRPC handlers, config)
- monitoring/ — (expected) folder for monitoring configs:
  - prometheus.yml — Prometheus static scrape configuration
  - grafana/ — optional Grafana dashboard JSONs
  - docker-compose.yml — optional compose file to run Prometheus + Grafana + app
- Dockerfile — container image production (app)
- README.md — this file

(If any of these files are missing, create them under the `monitoring/` folder or adapt the examples below.)

## Build and run locally
Prerequisites:
- Java 17+ (or the JDK version your project requires)
- Maven (or Gradle) depending on project setup

Build:
- mvn clean package

Run:
- java -jar target/<your-app>.jar
- Or from IDE run the Spring Boot application class.

Confirm actuator endpoints:
- Visit http://localhost:8081/actuator and verify `/actuator/prometheus` returns metrics text.

## Prometheus configuration (example)
Place this as `monitoring/prometheus.yml` or use it in your Prometheus container.

```yaml
# Example prometheus.yml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'traps-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['host.docker.internal:8081'] # use service name if running inside Docker (see Docker Compose example)
```

Notes:
- When running Prometheus in Docker Compose, replace `host.docker.internal:8081` with `traps-service:8081` (service name + port) or whatever your service is named on the compose network.

## Example Docker Compose for monitoring
Save this as `monitoring/docker-compose.yml` or in project root. This example runs:
- your Spring Boot app (built into an image or using `build:`)
- Prometheus
- Grafana

```yaml
version: '3.8'
services:
  traps-service:
    image: yourorg/traps-service:latest    # or use build: .
    ports:
      - "8081:8081"                        # expose app & actuator
    networks:
      - monitoring

  prometheus:
    image: prom/prometheus:latest
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml:ro
    ports:
      - "9090:9090"
    networks:
      - monitoring
    depends_on:
      - traps-service

  grafana:
    image: grafana/grafana:latest
    environment:
      - GF_SECURITY_ADMIN_USER=admin
      - GF_SECURITY_ADMIN_PASSWORD=admin
    ports:
      - "3000:3000"
    networks:
      - monitoring
    depends_on:
      - prometheus

networks:
  monitoring:
    driver: bridge
```

Tips:
- If you use `build:` for `traps-service`, ensure the Dockerfile exposes 8081.
- Place `prometheus.yml` next to this docker-compose.yml or update the volume path.

## Grafana setup
1. Open Grafana at http://localhost:3000 (default admin/admin).
2. Add a Prometheus data source:
   - URL: http://prometheus:9090 (if using compose network) or http://localhost:9090 (if running locally).
3. Import dashboards:
   - Use community dashboards for Spring Boot / Micrometer or build panels using Prometheus query expressions such as `jvm_memory_used_bytes`, `process_cpu_seconds_total`, or metrics with prefix `http_server_requests_seconds_bucket` (depending on your metrics).
   - Example dashboard sources:
     - Grafana dashboard repository: https://grafana.com/grafana/dashboards
     - Micrometer docs: https://micrometer.io/docs

## Useful Prometheus queries
- JVM memory: sum(jvm_memory_used_bytes) by (area)
- Request rate: sum(rate(http_server_requests_seconds_count[1m])) by (uri, status)
- CPU usage (process): rate(process_cpu_seconds_total[1m]) * 100

Adjust queries to match metric names emitted by your app (check `/actuator/prometheus`).

## Troubleshooting
- `/actuator/prometheus` returns an empty page:
  - Confirm the app has micrometer and prometheus dependencies and the Prometheus endpoint is enabled in application.properties/yml.
- Prometheus cannot scrape:
  - Check the target in Prometheus UI (http://localhost:9090/targets). Adjust target host or service name.
- Docker Compose DNS issues:
  - Use service names (e.g., `traps-service:8081`) inside the same compose network.
- Port conflicts:
  - Ensure 8081, 9090, 3000 are free or remap in docker-compose.

## Recommended application properties (example)
application.yml (excerpt):
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    prometheus:
      enabled: true
server:
  port: 8081
```

## References
- Spring Boot Actuator: https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html
- Micrometer Prometheus: https://micrometer.io/docs/registry/prometheus
- Prometheus docs: https://prometheus.io/docs/introduction/overview/
- Grafana docs: https://grafana.com/docs/grafana/latest/

## Final notes
- This README provides templates and examples. Adapt service names, ports, and file locations to match your project layout.
- If you want, add the `monitoring/` folder to the repo with:
  - prometheus.yml
  - docker-compose.yml
  - Grafana dashboards JSON files
Appache BenchMark
  \httpd-2.4.65-250724-Win64-VS17\Apache24\bin>ab -n 10000000 -c 50 -p data.json -T "application/json" http://localhost:8080/api/notifications
