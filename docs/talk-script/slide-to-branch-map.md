# Slide To Branch Map

| Slide | Branch/tag | Demo |
| --- | --- | --- |
| Setup | `00-baseline` / `v00-baseline` | Stack and observability |
| Slow endpoint, fast SQL | `01-http-inside-transaction` / `v01-http-inside-transaction` | `make load-bad-http` |
| Boundary fix | `02-short-transaction-boundary` / `v02-short-transaction-boundary` | `make load-good` |
| Proxy trap | `03-self-invocation-broken` / `v03-self-invocation-broken` | `/api/self-invocation/broken` |
| Proxy fix | `04-self-invocation-fixed` / `v04-self-invocation-fixed` | `/api/self-invocation/fixed` |
| Requires new | `05-requires-new-pool-pressure` / `v05-requires-new-pool-pressure` | `make load-requires-new` |
| Flush | `06-dirty-checking-and-flush` / `v06-dirty-checking-and-flush` | `/api/hibernate/flush-before-query/{id}` |
| Lazy loading | `07-lazy-loading-n-plus-one` / `v07-lazy-loading-n-plus-one` | `/api/hibernate/n-plus-one` |
| Rollback rules | `08-rollback-rules` / `v08-rollback-rules` | `/api/rollback/*` |
| Locks | `09-postgres-locks-long-transaction` / `v09-postgres-locks-long-transaction` | `make load-locks` |
| Outbox | `10-after-commit-and-outbox` / `v10-after-commit-and-outbox` | `/api/orders/outbox` |
| Recording | `11-final-demo-all-scenarios` / `v11-final-demo-all-scenarios` | all scenarios |
