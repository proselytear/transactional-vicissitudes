# Transactional Vicissitudes Lab

Production-like demo lab for the talk:

`The vicissitudes of @Transactional: how Spring preserves consistency and quietly breaks production`

The repository is intentionally built on the blocking Servlet + JPA + JDBC stack so the demo can show JDBC connection hold time, HikariCP pressure, PostgreSQL locks, Hibernate flush behavior, rollback rules, and p95/p99 latency under load.

## What This Project Demonstrates

`@Transactional` is not a magic correctness guarantee. It controls the lifetime of the persistence context, JDBC connection usage, flush timing, rollback behavior, lock duration, and the latency profile of user-facing endpoints.

The lab includes these scenarios:

| Step | Scenario | Main symptom |
| --- | --- | --- |
| 00 | Baseline | Runnable app and observability stack |
| 01 | HTTP inside transaction | Hikari active reaches max, pending grows |
| 02 | Short transaction boundary | Same remote delay, much lower connection pressure |
| 03 | Self-invocation broken | `@Transactional` is bypassed through `this` |
| 04 | Self-invocation fixed | Separate bean call goes through Spring proxy |
| 05 | `REQUIRES_NEW` pool pressure | One request can need two physical connections |
| 06 | Dirty checking and flush | SQL appears without explicit `save()`; flush is not commit |
| 07 | Lazy loading / N+1 | Read-only transaction still holds a connection |
| 08 | Rollback rules | Checked exceptions commit by default |
| 09 | PostgreSQL locks | Long transaction holds row lock and blocks another request |
| 10 | afterCommit / outbox | External side effects move outside the user transaction |
| 11 | Final demo | All endpoints available together |

## Dependency Decisions

Checked against Spring Boot 4.0.6 artifacts/docs:

- `org.springframework.boot:spring-boot-starter-webmvc` is used for Servlet MVC.
- There is no separate `spring-boot-starter-observability` in this setup.
- OpenTelemetry tracing uses `org.springframework.boot:spring-boot-starter-opentelemetry`.
- Prometheus metrics use `io.micrometer:micrometer-registry-prometheus`.
- JDBC observations use `net.ttddyy.observation:datasource-micrometer-spring-boot`.
- Flyway auto-configuration in Boot 4 uses `org.springframework.boot:spring-boot-starter-flyway`.
- Java toolchain is pinned to 25.

## Quick Start

```bash
make up
make seed
```

Open:

- App: http://localhost:8080
- Actuator health: http://localhost:8080/actuator/health
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000, login `admin` / `admin`
- WireMock: http://localhost:8089/__admin

Useful checks:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/prometheus | head
curl http://localhost:8080/api/demo/state
curl http://localhost:8080/api/demo/hikari
```

## Architecture

JMeter and curl drive a Spring Boot 4 MVC app. The app uses Spring Data JPA, Hibernate, HikariCP, and PostgreSQL. WireMock emulates a slow payment service. Prometheus scrapes the app and postgres-exporter. Grafana provisions dashboards for Prometheus, Loki, and Tempo. Tempo receives OTLP traces. Loki receives JSON file logs via promtail.

See [docs/architecture/c4-container.puml](docs/architecture/c4-container.puml).

## Demo Scenarios

### 00 Baseline

Start the stack and seed demo data:

```bash
make up
make seed
```

Expected: app health is UP, Prometheus targets are UP, Grafana dashboards are provisioned.

### 01 HTTP Inside Transaction

```bash
make reset
make seed
make load-bad-http
```

Watch `Hikari Pool Pressure`.

Main point: SQL can be fast while the endpoint is slow because requests are waiting for a free JDBC connection. In this scenario request time is approximately transaction time, and transaction time is approximately connection hold time.

### 02 Short Transaction Boundary

```bash
make reset
make seed
make load-good
```

The external payment delay is still present, but the connection is released before the HTTP call. Request time is greater than transaction time, and connection hold time is minimal.

### 03 Self-Invocation Broken

```bash
curl -X POST http://localhost:8080/api/self-invocation/broken
```

The inner method has `@Transactional`, but it is invoked through `this`, so the Spring proxy is bypassed. The log includes `selfInvocation=broken transactionActive=false`.

### 04 Self-Invocation Fixed

```bash
curl -X POST http://localhost:8080/api/self-invocation/fixed
```

The inner method is moved to another Spring bean, the call goes through the proxy, transaction is active, and rollback works.

### 05 REQUIRES_NEW Pool Pressure

```bash
make reset
make seed
make load-requires-new
```

`REQUIRES_NEW` is not just a nested logical block. It suspends the outer transaction and starts another physical transaction, which can consume another JDBC connection.

### 06 Dirty Checking And Flush

```bash
CUSTOMER_ID=$(curl -fsS http://localhost:8080/api/demo/first-customer-id | sed -n 's/.*"customerId":"\([^"]*\)".*/\1/p')
curl -X POST "http://localhost:8080/api/hibernate/dirty-checking/${CUSTOMER_ID}"
curl -X POST "http://localhost:8080/api/hibernate/flush-before-query/${CUSTOMER_ID}"
```

Flush is not commit. It sends SQL to PostgreSQL before commit, and locks can already appear.

### 07 Lazy Loading And N+1

```bash
curl http://localhost:8080/api/hibernate/n-plus-one
curl http://localhost:8080/api/hibernate/n-plus-one-fixed
```

The bad variant touches a lazy collection inside mapping. The fixed variant uses an explicit fetch plan.

### 08 Rollback Rules

```bash
curl -X POST http://localhost:8080/api/rollback/runtime-exception
curl -X POST http://localhost:8080/api/rollback/checked-exception
curl -X POST http://localhost:8080/api/rollback/checked-exception-rollback-for
```

Runtime exceptions roll back. Checked exceptions commit by default unless `rollbackFor` is configured. Rollback rules are part of the business contract.

### 09 PostgreSQL Locks

```bash
ORDER_ID=$(curl -fsS http://localhost:8080/api/demo/state | sed -n 's/.*"id":"\([^"]*\)".*/\1/p' | head -n 1)
curl -X POST "http://localhost:8080/api/locks/hold/${ORDER_ID}?holdMs=10000" &
sleep 1
curl -X POST "http://localhost:8080/api/locks/update/${ORDER_ID}"
curl http://localhost:8080/api/locks/postgres
```

The second request waits for the row lock. The PostgreSQL dashboard shows transaction age and lock waits.

### 10 afterCommit / Outbox

```bash
curl -X POST http://localhost:8080/api/orders/outbox -H 'Content-Type: application/json' -d '{"amount":"42.00"}'
```

Business data and outbox record are written atomically. The publisher retries outside the user transaction.

### 11 Final Demo

This branch exposes all endpoints together so conference recordings do not require branch switching.

```bash
make up
make seed
make load-bad-http
make load-good
make load-requires-new
make load-locks
```

## Dashboards

- Transactional Overview
- Hikari Pool Pressure
- PostgreSQL Locks
- Hibernate Flush and Lazy Loading
- Rollback Rules
- Traces and Logs

## Load Tests

- `load-tests/jmeter/bad-http-inside-transaction.jmx`
- `load-tests/jmeter/good-short-transaction.jmx`
- `load-tests/jmeter/requires-new-pressure.jmx`
- `load-tests/jmeter/lock-contention.jmx`
- `load-tests/jmeter/all-scenarios.jmx`

## Tests

```bash
./gradlew clean test
```

The tests use PostgreSQL Testcontainers and cover rollback rules, self-invocation behavior, `REQUIRES_NEW`, and boundary behavior.

## Troubleshooting

- If Grafana is empty, wait 10-20 seconds and refresh. Dashboards are provisioned from files.
- If Prometheus target `transactional-app` is DOWN, check `docker compose logs app`.
- If `make load-locks` cannot find an order, run `make seed`.
- If Docker has stale volumes, run `make clean`.

## Known Limitations

- The branch sequence is represented by real git branches/tags plus branch notes; the final implementation keeps all scenarios available together for live demos.
- Dashboards use standard Micrometer/Prometheus metric names for Spring Boot 4. If a future Boot/Micrometer version renames a metric, update the PromQL after checking `/actuator/prometheus`.
- Local Loki ingestion uses promtail over an app log volume for portability.
