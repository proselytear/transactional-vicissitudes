# 03-self-invocation-broken

Broken proxy scenario: `outer()` calls `this.innerTransactional()`. The annotation is present, but Spring proxy is bypassed.

Run:

```bash
curl -X POST http://localhost:8080/api/self-invocation/broken
```

Expected symptoms: response says the row persisted despite an exception; logs include `selfInvocation=broken transactionActive=false`.
