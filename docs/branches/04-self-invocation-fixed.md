# 04-self-invocation-fixed

Fix: move the inner transactional method to another Spring bean.

Run:

```bash
curl -X POST http://localhost:8080/api/self-invocation/fixed
```

Expected symptoms: transaction is active inside the inner bean and runtime exception rolls back the insert.
