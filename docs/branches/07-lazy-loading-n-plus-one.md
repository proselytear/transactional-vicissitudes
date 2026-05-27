# 07-lazy-loading-n-plus-one

Bad endpoint maps customers and touches a lazy collection, causing N+1 SELECTs inside a read-only transaction.

Run:

```bash
curl http://localhost:8080/api/hibernate/n-plus-one
curl http://localhost:8080/api/hibernate/n-plus-one-fixed
```

Expected symptoms: more SQL and longer transaction/connection hold time in the bad variant.
