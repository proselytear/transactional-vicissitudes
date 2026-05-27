# 09-postgres-locks-long-transaction

Long transaction holds a PostgreSQL row lock while sleeping.

Run:

```bash
make reset
make seed
make load-locks
```

Expected symptoms: second request waits; PostgreSQL diagnostics show blocked and blocking sessions; endpoint latency rises.
