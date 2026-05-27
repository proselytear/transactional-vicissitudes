# 05-requires-new-pool-pressure

`REQUIRES_NEW` suspends the outer transaction and starts another physical transaction.

Run:

```bash
make reset
make seed
make load-requires-new
```

Expected symptoms: active connections reach max sooner than ordinary load; pending appears earlier; `demo_requires_new_calls_total` increases.

Main conclusion: `REQUIRES_NEW` is separate physical transaction work and separate connection pressure.
