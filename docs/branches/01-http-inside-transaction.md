# 01-http-inside-transaction

Bad implementation: remote payment call runs inside `@Transactional`.

Run:

```bash
make reset
make seed
make load-bad-http
```

Expected symptoms: Hikari active reaches max, pending becomes positive, p95/p99 grows, SQL itself is not necessarily slow.

Main conclusion: SQL can be fast, but the endpoint can be slow because the request waits for a free JDBC connection.
