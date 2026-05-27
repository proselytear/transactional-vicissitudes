# 06-dirty-checking-and-flush

Dirty checking demo changes a managed entity without explicit `save()`. Flush-before-query demo shows SQL can happen before commit.

Run:

```bash
CUSTOMER_ID=$(curl -fsS http://localhost:8080/api/demo/first-customer-id | sed -n 's/.*"customerId":"\([^"]*\)".*/\1/p')
curl -X POST "http://localhost:8080/api/hibernate/dirty-checking/${CUSTOMER_ID}"
curl -X POST "http://localhost:8080/api/hibernate/flush-before-query/${CUSTOMER_ID}"
```

Expected symptoms: SQL UPDATE appears in logs. Flush is not commit, but locks can already appear.
