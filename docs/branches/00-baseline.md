# 00-baseline

Runnable baseline: Spring Boot 4 MVC/JPA app, PostgreSQL, WireMock, Prometheus, Grafana, Tempo, Loki, and seed/reset endpoints.

Run:

```bash
make up
make seed
```

Expected symptoms: app health is UP, Prometheus targets are UP, Grafana dashboards are provisioned.
