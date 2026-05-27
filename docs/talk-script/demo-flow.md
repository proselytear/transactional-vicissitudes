# Demo Flow

1. Start baseline: `make up`, `make seed`.
2. Open Grafana at http://localhost:3000.
3. Open `Transactional Overview` and verify HTTP, Hikari, JVM, and custom metrics are moving.
4. Run `make load-bad-http`.
5. Open `Hikari Pool Pressure` and show active=max, pending>0, and p95/p99 rising.
6. Explain that PostgreSQL SQL is not the slow part; requests wait for a JDBC connection held during remote HTTP.
7. Run `make reset`, `make seed`, `make load-good`.
8. Compare bad vs good p95/p99 and Hikari pending.
9. Run self-invocation endpoints and show `transactionActive=false` vs `true`.
10. Run `make load-requires-new` and show active connections grow faster.
11. Trigger dirty checking and flush endpoints; show SQL logs and explain flush is not commit.
12. Trigger N+1 endpoint and compare with fixed endpoint.
13. Trigger rollback endpoints and show checked exception commit-by-default behavior.
14. Run lock demo and open `PostgreSQL Locks`.
15. Trigger outbox endpoint and show pending/publish metrics.
16. Finish with traces/logs view: a bad scenario trace includes the payment call while transaction logs show active transaction.
