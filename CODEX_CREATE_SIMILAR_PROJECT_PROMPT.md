# Prompt For Codex: Build A Production-Like Transactional Demo Lab

Ты - senior Java/Spring архитектор, platform engineer и преподаватель. Нужно создать полноценный демонстрационный production-like репозиторий для технического доклада о том, как `@Transactional` влияет не только на корректность данных, но и на latency, JDBC connection pool, locks, Hibernate flush behavior, rollback rules и observability.

Проект должен быть не CRUD-игрушкой, а demo-lab, который можно показывать через скриншоты кода, Grafana dashboards, Prometheus metrics, traces и structured logs.

## 1. Цель проекта

Создай репозиторий:

```text
transactional-vicissitudes-lab
```

Главная идея:

```text
@Transactional выглядит как одна безопасная аннотация.
Но в production она управляет временем жизни JDBC connection,
моментом Hibernate flush, rollback behavior, PostgreSQL lock duration
и p95/p99 latency пользовательских endpoint'ов.
```

Проект должен демонстрировать один бизнес-сценарий в нескольких вариантах:

```text
Клиент создает заказ.
Приложение сохраняет заказ в PostgreSQL.
Приложение вызывает внешний payment-service.
Приложение меняет статус заказа.
Приложение пишет аудит.
Приложение возвращает ответ.
```

На этом сценарии нужно показать:

1. Плохой вариант: внешний HTTP-вызов внутри `@Transactional`.
2. Хороший вариант: короткая transaction boundary, HTTP-вызов снаружи.
3. Self-invocation: `@Transactional` не срабатывает при вызове через `this`.
4. Исправление self-invocation через отдельный Spring bean.
5. `REQUIRES_NEW`: один request может одновременно занимать два JDBC connection.
6. Dirty checking: `UPDATE` без явного `save()`.
7. Flush before query: SQL уходит в БД раньше commit.
8. Lazy loading / N+1 внутри read-only transaction.
9. Checked exception не делает rollback по умолчанию.
10. Long transaction держит PostgreSQL row lock.
11. `afterCommit` и outbox как альтернативы внешним side effects внутри transaction.
12. Опционально: virtual threads не лечат исчерпание JDBC pool.

## 2. Технологии

Используй:

- Java 25.
- Spring Boot 4.x.
- Gradle Kotlin DSL.
- Spring Web MVC / Servlet stack, не reactive.
- Spring Data JPA.
- Hibernate.
- PostgreSQL.
- HikariCP.
- Flyway.
- Spring Actuator.
- Micrometer Observation.
- Micrometer Prometheus registry.
- Micrometer Tracing bridge OpenTelemetry.
- OpenTelemetry OTLP exporter.
- JSON structured logging с `traceId` / `spanId`.
- Dockerfile.
- docker-compose.yml.
- Grafana.
- Prometheus.
- Tempo.
- Loki + promtail или другой простой stable log shipping путь.
- PostgreSQL exporter.
- WireMock для внешнего payment-service с управляемыми задержками.
- JMeter сценарии нагрузки.
- Makefile.

Перед реализацией проверь актуальные dependency coordinates для Spring Boot 4. Если существует актуальный `spring-boot-starter-observability`, используй его. Если отдельного starter нет, используй корректную комбинацию:

- `spring-boot-starter-actuator`;
- Micrometer Observation;
- Micrometer Prometheus registry;
- Micrometer Tracing bridge OpenTelemetry;
- OpenTelemetry OTLP exporter;
- при необходимости отдельный datasource/JDBC observability module, если он требуется актуальной версией Spring Boot.

Не используй Lombok. DTO делай через Java records. Не используй reactive stack.

## 3. Git branches and tags

Создай runnable ветки и annotated tags:

```text
main
00-baseline
01-http-inside-transaction
02-short-transaction-boundary
03-self-invocation-broken
04-self-invocation-fixed
05-requires-new-pool-pressure
06-dirty-checking-and-flush
07-lazy-loading-n-plus-one
08-rollback-rules
09-postgres-locks-long-transaction
10-after-commit-and-outbox
11-final-demo-all-scenarios
```

Tags:

```text
v00-baseline
v01-http-inside-transaction
v02-short-transaction-boundary
v03-self-invocation-broken
v04-self-invocation-fixed
v05-requires-new-pool-pressure
v06-dirty-checking-and-flush
v07-lazy-loading-n-plus-one
v08-rollback-rules
v09-postgres-locks-long-transaction
v10-after-commit-and-outbox
v11-final-demo-all-scenarios
```

Если среда не позволяет реально создать ветки, создай `docs/branches/*.md` с описанием каждого шага. Приоритет - реальные git branches.

## 4. Структура проекта

Сгенерируй структуру:

```text
transactional-vicissitudes-lab/
  README.md
  Makefile
  docker-compose.yml
  Dockerfile
  .env.example
  .gitignore
  build.gradle.kts
  settings.gradle.kts
  gradle/
  gradlew
  gradlew.bat

  src/main/java/net/example/transactional/
    TransactionalDemoApplication.java
    config/
      RestClientConfig.java
      TransactionLoggingConfig.java
    api/
      DemoController.java
      OrderController.java
      HibernateDemoController.java
      LockDemoController.java
      RollbackDemoController.java
    application/
      OrderFacade.java
      BadTransactionalOrderService.java
      GoodTransactionalOrderService.java
      SelfInvocationBrokenService.java
      SelfInvocationFixedFacade.java
      InnerTransactionalService.java
      RequiresNewAuditService.java
      DirtyCheckingDemoService.java
      LazyLoadingDemoService.java
      RollbackRulesDemoService.java
      LockDemoService.java
      OutboxOrderService.java
      OutboxPublisher.java
    domain/
      Order.java
      OrderStatus.java
      PaymentAttempt.java
      AuditEvent.java
      OutboxMessage.java
      OutboxStatus.java
      Customer.java
      CustomerProfile.java
    repository/
      OrderRepository.java
      PaymentAttemptRepository.java
      AuditEventRepository.java
      OutboxMessageRepository.java
      CustomerRepository.java
    external/
      PaymentClient.java
      PaymentResponse.java
    metrics/
      TransactionMetrics.java
      ScenarioObservationService.java
      HikariMetricsReader.java
    dto/
      CreateOrderRequest.java
      CreateOrderResponse.java
      ScenarioResponse.java
      ErrorResponse.java

  src/main/resources/
    application.yml
    application-local.yml
    application-demo.yml
    db/migration/
      V001__init.sql
      V002__demo_indexes.sql
      V003__outbox.sql
    logback-spring.xml

  src/test/java/net/example/transactional/
    TransactionalBehaviorTest.java
    RollbackRulesTest.java
    SelfInvocationTest.java
    RequiresNewTest.java
    OutboxPublisherTest.java
    TestcontainersIntegrationTest.java

  infra/
    prometheus/
      prometheus.yml
      alerts.yml
    grafana/
      provisioning/datasources/datasources.yml
      provisioning/dashboards/dashboards.yml
      dashboards/
        transactional-overview.json
        hikari-pool-pressure.json
        postgres-locks.json
        hibernate-flush-lazy.json
        rollback-rules.json
        traces-and-logs.json
    tempo/tempo.yml
    loki/loki.yml
    promtail/promtail.yml
    wiremock/mappings/
      payment-fast.json
      payment-slow.json
      payment-timeout.json
      payment-random-delay.json
    postgres-exporter/queries.yaml

  load-tests/
    jmeter/
      bad-http-inside-transaction.jmx
      good-short-transaction.jmx
      requires-new-pressure.jmx
      lock-contention.jmx
      all-scenarios.jmx
    scripts/
      run-bad-http-inside-transaction.sh
      run-good-short-transaction.sh
      run-requires-new-pressure.sh
      run-lock-contention.sh
      run-all-scenarios.sh

  docs/
    talk-script/
      demo-flow.md
      slide-to-branch-map.md
      screenshots-to-capture.md
      expected-metrics.md
    architecture/
      c4-container.puml
      sequence-bad-http-inside-tx.puml
      sequence-good-boundary.puml
      sequence-requires-new.puml
      sequence-lock-contention.puml
      sequence-outbox.puml
    branches/
      00-baseline.md
      ...
```

## 5. Build requirements

`build.gradle.kts`:

- Java toolchain 25.
- Spring Boot 4.x plugin.
- Gradle Kotlin DSL.
- Dependency management through Spring Boot plugin.
- Dependencies:
  - Spring Web MVC starter;
  - Spring Data JPA;
  - JDBC;
  - Validation;
  - Actuator;
  - Prometheus registry;
  - Micrometer tracing bridge OpenTelemetry;
  - OpenTelemetry OTLP exporter;
  - PostgreSQL driver;
  - Flyway core + PostgreSQL support;
  - Testcontainers JUnit Jupiter + PostgreSQL;
  - Spring Boot test.

Do not use Lombok.

## 6. Domain model

Use UUID primary keys.

`Order`:

- id;
- orderNumber;
- customerId;
- status;
- amount;
- paymentExternalId;
- `@Version long version`;
- createdAt;
- updatedAt.

Statuses:

```text
NEW
PAYMENT_PENDING
PAID
FAILED
CANCELLED
```

`PaymentAttempt`:

- id;
- orderId;
- externalPaymentId;
- status;
- requestPayload;
- responsePayload;
- createdAt.

`AuditEvent`:

- id;
- aggregateType;
- aggregateId;
- eventType;
- payload;
- createdAt.

`Customer`:

- id;
- name;
- profile `@OneToOne(fetch = FetchType.LAZY)`;
- orders `@OneToMany(fetch = FetchType.LAZY)`;
- createdAt;
- updatedAt.

`CustomerProfile`:

- id;
- customer;
- phone;
- loyaltyLevel;
- lastViewedAt.

`OutboxMessage`:

- id;
- aggregateType;
- aggregateId;
- eventType;
- payload;
- status;
- attempts;
- createdAt;
- publishedAt.

## 7. API endpoints

System:

```http
POST /api/demo/reset
POST /api/demo/seed
GET  /api/demo/state
GET  /api/demo/hikari
GET  /api/demo/first-customer-id
```

Orders:

```http
POST /api/orders/bad-http-inside-transaction
POST /api/orders/good-short-transaction
POST /api/orders/requires-new-audit
POST /api/orders/outbox
POST /api/orders/after-commit
GET  /api/orders/{id}
```

Self-invocation:

```http
POST /api/self-invocation/broken
POST /api/self-invocation/fixed
```

Hibernate:

```http
POST /api/hibernate/dirty-checking/{customerId}
POST /api/hibernate/flush-before-query/{customerId}
GET  /api/hibernate/lazy-loading/{customerId}
GET  /api/hibernate/n-plus-one
GET  /api/hibernate/n-plus-one-fixed
```

Rollback:

```http
POST /api/rollback/runtime-exception
POST /api/rollback/checked-exception
POST /api/rollback/checked-exception-rollback-for
GET  /api/rollback/state
```

Locks:

```http
POST /api/locks/hold/{orderId}?holdMs=10000
POST /api/locks/update/{orderId}
GET  /api/locks/postgres
```

`GET /api/locks/postgres` must return structured JSON arrays, not JSON encoded as strings. Use `clock_timestamp() - xact_start` for transaction age in PostgreSQL diagnostics.

## 8. Required scenarios

### 01 HTTP inside transaction

Implement intentionally bad code:

```java
@Transactional
public CreateOrderResponse createOrderBad(CreateOrderRequest request) {
    Order order = orderRepository.save(Order.newOrder(...));
    auditEventRepository.save(...);

    PaymentResponse payment = paymentClient.charge(...); // inside transaction

    order.markPaid(payment.externalPaymentId());
    paymentAttemptRepository.save(...);
    return CreateOrderResponse.from(order);
}
```

Expected symptoms under load:

- Hikari active connections close to max;
- Hikari pending connections > 0;
- Hikari connection timeouts may increase;
- endpoint p95/p99 grows;
- SQL can still be fast.

### 02 Short transaction boundary

Implement good version:

```java
public CreateOrderResponse createOrderGood(CreateOrderRequest request) {
    Order order = createOrderInShortTransaction(request);
    PaymentResponse payment = paymentClient.charge(...); // outside transaction
    Order paid = markPaidInShortTransaction(order.getId(), payment.externalPaymentId());
    return CreateOrderResponse.from(paid);
}
```

Expected result:

- HTTP request still waits for external service;
- JDBC connection is not held during payment call;
- Hikari active/pending improve.

### 03 Self-invocation broken

Show:

```java
public void outer() {
    innerTransactional(); // this call bypasses Spring proxy
}

@Transactional
public void innerTransactional() {
    orderRepository.save(...);
    throw new RuntimeException("Expected rollback");
}
```

Response should include:

- `transactionActive`;
- whether data persisted;
- exception type.

### 04 Self-invocation fixed

Move inner method to another Spring bean. Prove rollback works.

### 05 REQUIRES_NEW pool pressure

Show:

```java
@Transactional
public void createOrderWithRequiresNewAudit(...) {
    Order order = orderRepository.save(...);
    auditService.writeAuditRequiresNew(order.getId(), "ORDER_CREATED");
    paymentClient.charge(...);
    order.markPaid(...);
}

@Transactional(propagation = Propagation.REQUIRES_NEW)
public void writeAuditRequiresNew(...) {
    auditEventRepository.save(...);
}
```

Explain:

```text
REQUIRES_NEW is not just nested code.
It is a separate physical transaction and can take a second JDBC connection.
```

### 06 Dirty checking and flush

Dirty checking:

```java
@Transactional
public ScenarioResponse updateLastViewed(UUID customerId) {
    Customer customer = customerRepository.findWithProfileById(customerId).orElseThrow();
    customer.getProfile().setLastViewedAt(Instant.now());
    return ScenarioResponse.ok(... Map.of("saveCalled", false));
}
```

Flush before query:

```java
@Transactional
public ScenarioResponse flushBeforeQuery(UUID customerId) {
    Customer customer = customerRepository.findById(customerId).orElseThrow();
    customer.rename("customer-" + Instant.now().toEpochMilli());
    long count = customerRepository.count(); // may trigger flush
    return ScenarioResponse.ok(... Map.of("flushIsCommit", false));
}
```

Document:

```text
Flush is not commit.
Flush sends SQL to DB inside the same transaction.
The transaction can still roll back, but SQL and locks may already exist.
```

### 07 Lazy loading / N+1

Bad:

```java
@Transactional(readOnly = true)
public List<CustomerDto> listCustomersBad() {
    return customerRepository.findAll().stream()
        .map(customer -> dto(customer, customer.getOrders().size()))
        .toList();
}
```

Fixed:

- fetch join;
- entity graph;
- or projection.

### 08 Rollback rules

Implement:

```java
@Transactional
public void runtimeExceptionRollback() {
    orderRepository.saveAndFlush(...);
    throw new IllegalStateException("rollback expected");
}

@Transactional
public void checkedExceptionNoRollbackByDefault() throws IOException {
    orderRepository.save(...);
    throw new IOException("commit by default");
}

@Transactional(rollbackFor = Exception.class)
public void checkedExceptionRollbackFor() throws IOException {
    orderRepository.save(...);
    throw new IOException("rollback expected");
}
```

Tests must prove:

- runtime exception rolls back;
- checked exception commits by default;
- `rollbackFor = Exception.class` rolls back checked exception.

### 09 PostgreSQL locks / long transaction

Use pessimistic lock:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select o from Order o where o.id = :id")
Optional<Order> findByIdForUpdate(UUID id);
```

Demo:

1. Request A calls `/api/locks/hold/{orderId}?holdMs=10000`.
2. Request B calls `/api/locks/update/{orderId}`.
3. Request B waits.
4. PostgreSQL diagnostics show lock wait.
5. Grafana latency grows.

Limit `holdMs`, for example `0..60000`, so the demo cannot accidentally sleep forever.

### 10 afterCommit / outbox

`afterCommit`:

```java
@Transactional
public CreateOrderResponse createOrderWithAfterCommit(...) {
    Order order = orderRepository.save(...);
    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
        @Override
        public void afterCommit() {
            paymentClient.charge(...);
        }
    });
    return CreateOrderResponse.from(order);
}
```

Explain:

- side effect runs after commit;
- it does not hold transaction connection;
- if app dies after commit before side effect, event can be lost.

Outbox:

```java
@Transactional
public CreateOrderResponse createOrderWithOutbox(...) {
    Order order = orderRepository.save(...);
    outboxRepository.save(OutboxMessage.orderCreated(order));
    return CreateOrderResponse.from(order);
}
```

Publisher:

- Do not call external HTTP inside one long DB transaction.
- Load pending messages in a short transaction.
- Call external service outside transaction.
- Mark published in a short transaction.
- On failure, keep message pending and increment attempts.

Add a test proving external payment call in publisher happens outside a transaction.

## 9. Observability

Metrics must include:

HTTP:

- request rate by URI;
- error rate by URI/status;
- p50/p95/p99 latency by URI.

Hikari:

- active connections;
- idle connections;
- pending threads;
- max pool size;
- connection timeouts;
- acquire time p95/p99;
- usage time p95/p99.

PostgreSQL:

- active sessions;
- idle in transaction;
- lock waits;
- longest transaction age;
- commits/rollbacks.

Custom metrics:

```text
demo_scenario_requests_total{scenario,outcome}
demo_scenario_duration_seconds_bucket{scenario,outcome}
demo_transaction_duration_seconds_bucket{scenario,outcome}
demo_external_payment_duration_seconds_bucket{scenario,outcome}
demo_requires_new_calls_total{outcome}
demo_rollback_events_total{exception_type,rollback}
demo_outbox_messages_pending
demo_outbox_publish_attempts_total{outcome}
demo_lock_hold_duration_seconds_bucket
```

Use only low-cardinality tags. Never use orderId, customerId, requestId, raw URL with IDs or exception message as metric tags.

Traces:

- HTTP server span;
- payment client span;
- custom observation span around scenario;
- outbox publish span.

Logs:

- JSON;
- include scenario, transactionActive, traceId, spanId where possible;
- may include orderId/customerId in logs, but not in metric tags.

## 10. Grafana dashboards

Provision dashboards automatically.

Create:

1. `transactional-overview.json`
   - HTTP RPS;
   - HTTP p50/p95/p99;
   - errors;
   - scenario duration;
   - transaction duration;
   - external payment duration;
   - Hikari active/idle/pending/max;
   - Tomcat threads;
   - Hikari timeouts.

2. `hikari-pool-pressure.json`
   - active vs max;
   - pending;
   - timeouts;
   - acquire p95/p99;
   - usage p95/p99;
   - bad vs good comparison;
   - REQUIRES_NEW calls.

3. `postgres-locks.json`
   - active sessions filtered by `datname`;
   - idle in transaction;
   - lock waiting sessions;
   - longest transaction seconds;
   - lock endpoint latency.

4. `hibernate-flush-lazy.json`
   - Hibernate sessions opened;
   - Hibernate flushes;
   - `/api/hibernate/*` endpoint latency;
   - logs filtered by dirty checking / flush.

5. `rollback-rules.json`
   - rollback events by exception type;
   - PostgreSQL commits/rollbacks;
   - logs filtered by rollback scenarios.

6. `traces-and-logs.json`
   - recent logs;
   - bad scenario logs;
   - outbox backlog and publish attempts;
   - trace/log correlation instructions.

After implementation, query Prometheus API for every dashboard PromQL expression and fix parse errors or wrong metric names.

## 11. JMeter scenarios

Create:

- `bad-http-inside-transaction.jmx`: 50 threads, ramp-up 10 sec, duration 120 sec.
- `good-short-transaction.jmx`: same profile.
- `requires-new-pressure.jmx`: 30-50 threads.
- `lock-contention.jmx`: one lock holder and multiple updaters.
- `all-scenarios.jmx`: mixed workload.

Add scripts:

```text
run-bad-http-inside-transaction.sh
run-good-short-transaction.sh
run-requires-new-pressure.sh
run-lock-contention.sh
run-all-scenarios.sh
```

## 12. Makefile

Include:

```makefile
up:
	docker compose up -d --build

down:
	docker compose down

clean:
	docker compose down -v --remove-orphans

logs:
	docker compose logs -f app

seed:
	curl -X POST http://localhost:8080/api/demo/seed

reset:
	curl -X POST http://localhost:8080/api/demo/reset

health:
	curl http://localhost:8080/actuator/health

load-bad-http:
	./load-tests/scripts/run-bad-http-inside-transaction.sh

load-good:
	./load-tests/scripts/run-good-short-transaction.sh

load-requires-new:
	./load-tests/scripts/run-requires-new-pressure.sh

load-locks:
	./load-tests/scripts/run-lock-contention.sh

load-all:
	./load-tests/scripts/run-all-scenarios.sh
```

## 13. Documentation

README must include:

- What the project demonstrates.
- Quick start.
- Architecture.
- Scenario list.
- Dashboard list.
- Load test commands.
- Expected symptoms.
- Troubleshooting.
- How to capture screenshots for a talk.

Docs must include:

- `docs/talk-script/demo-flow.md`;
- `docs/talk-script/slide-to-branch-map.md`;
- `docs/talk-script/screenshots-to-capture.md`;
- `docs/talk-script/expected-metrics.md`;
- PlantUML C4 and sequence diagrams.

## 14. Tests

Add tests:

- `RollbackRulesTest`;
- `SelfInvocationTest`;
- `RequiresNewTest`;
- `TransactionalBehaviorTest`;
- `OutboxPublisherTest`;
- `TestcontainersIntegrationTest`.

Tests must be meaningful, not only context-load placeholders.

## 15. Quality bar

Avoid LLM slop:

- no empty config classes;
- no placeholder dashboards;
- no fake TODO scenarios;
- no untested critical behavior;
- no dashboards with PromQL parse errors;
- no JSON encoded as strings where structured JSON is expected;
- no high-cardinality metric tags;
- no external HTTP call inside outbox publisher DB transaction;
- no `findAll().stream().findFirst()` for demo seed lookup if a repository method can express intent;
- no nullable values passed to `Map.of(...)`.

Use comments only for intentional demo anti-patterns:

```java
// DEMO ONLY: intentionally holds transaction and DB connection.
```

## 16. Final verification

Before finishing, run:

```bash
./gradlew clean test
docker compose config
jq empty infra/grafana/dashboards/*.json
xmllint --noout load-tests/jmeter/*.jmx
docker compose build
docker compose up -d
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/prometheus | head
curl http://localhost:9090/api/v1/targets
curl -u admin:admin http://localhost:3000/api/search
```

Also:

- seed demo data;
- call at least one endpoint from each scenario group;
- verify Prometheus has custom metrics;
- verify dashboard PromQL expressions through Prometheus API;
- verify Grafana dashboards are provisioned.

## 17. Output format

At the end, report:

1. Repository path.
2. Created branches and tags.
3. Quick start commands.
4. Local URLs:
   - app;
   - Grafana;
   - Prometheus;
   - WireMock.
5. Dashboard list.
6. JMeter scenario list.
7. Demo flow.
8. Verification commands and results.
9. Known limitations.

