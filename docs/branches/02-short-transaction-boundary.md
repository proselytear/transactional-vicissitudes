# 02-short-transaction-boundary

Fix: order creation and status update are two short transactions; remote HTTP happens between them outside any transaction.

Run:

```bash
make reset
make seed
make load-good
```

Expected symptoms: lower active connections, near-zero pending, better p95/p99, higher throughput under the same WireMock delay.

Comparison:

```text
Bad:  request time ~= tx time ~= connection hold time
Good: request time > tx time; connection hold time is minimal
```
