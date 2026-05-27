# Screenshots To Capture

- `01_bad_hikari_pending.png`: Hikari pending grows during bad HTTP-inside-transaction load.
- `02_bad_http_p99.png`: bad endpoint p99 spike.
- `03_good_hikari_normal.png`: good endpoint keeps pending near zero.
- `04_requires_new_active_connections.png`: REQUIRES_NEW active connections grow faster.
- `05_postgres_locks.png`: lock wait and long transaction.
- `06_dirty_checking_sql_logs.png`: UPDATE appears without explicit save.
- `07_rollback_checked_commit.png`: checked exception produces committed row.
- `08_outbox_backlog.png`: outbox pending/published metrics.
