# Expected Metrics

Bad HTTP inside transaction:

- `hikaricp_connections_active` approaches `hikaricp_connections_max`.
- `hikaricp_connections_pending` becomes positive.
- `hikaricp_connections_timeout_total` can increase.
- `http_server_requests_seconds_bucket` p95/p99 rises for `/api/orders/bad-http-inside-transaction`.

Good short transaction:

- Hikari active stays lower under the same WireMock delay.
- Pending stays close to zero.
- Scenario duration includes remote delay, but transaction duration is short.

REQUIRES_NEW:

- `demo_requires_new_calls_total` increases.
- `demo_transaction_depth` shows nested transaction activity.
- Hikari active grows faster than plain order creation.

Rollback:

- `demo_rollback_events_total{exception_type="IOException",rollback="false"}` increases for checked exception default behavior.
- `demo_rollback_events_total{exception_type="IOException",rollback="true"}` increases for `rollbackFor`.

Outbox:

- `demo_outbox_messages_pending` tracks pending records.
- `demo_outbox_publish_attempts_total{outcome="success"}` increases when publisher succeeds.
