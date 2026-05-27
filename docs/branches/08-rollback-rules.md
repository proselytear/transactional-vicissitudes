# 08-rollback-rules

Runtime exception rolls back. Checked exception commits by default. `rollbackFor = Exception.class` changes the contract.

Run:

```bash
curl -X POST http://localhost:8080/api/rollback/runtime-exception
curl -X POST http://localhost:8080/api/rollback/checked-exception
curl -X POST http://localhost:8080/api/rollback/checked-exception-rollback-for
```

Expected symptoms: checked exception endpoint increases order count; rollbackFor endpoint does not.

Main conclusion: rollback rules are part of the business operation contract.
