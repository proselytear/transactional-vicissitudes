# 10-after-commit-and-outbox

Alternatives to external side effects inside the user transaction:

- `afterCommit`: side effect starts after commit, but can be lost if the process dies.
- Outbox: business data and event are committed atomically; publisher retries outside the user transaction.

Run:

```bash
curl -X POST http://localhost:8080/api/orders/outbox -H 'Content-Type: application/json' -d '{"amount":"42.00"}'
```

Expected symptoms: `demo_outbox_messages_pending` and `demo_outbox_publish_attempts_total` move.
