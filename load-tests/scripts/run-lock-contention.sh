#!/usr/bin/env bash
set -euo pipefail
mkdir -p load-tests/results
ORDER_ID="${ORDER_ID:-$(curl -fsS http://localhost:8080/api/demo/state | sed -n 's/.*"id":"\([^"]*\)".*/\1/p' | head -n 1)}"
if [ -z "${ORDER_ID}" ]; then
  echo "No order id found. Run make seed first or set ORDER_ID." >&2
  exit 1
fi
curl -fsS -X POST "http://localhost:8080/api/locks/hold/${ORDER_ID}?holdMs=${HOLD_MS:-10000}" >/tmp/tx-lock-hold.out 2>&1 &
sleep 1
docker compose run --rm jmeter -n -t /tests/lock-contention.jmx -l /results/lock-contention.jtl -JorderId="${ORDER_ID}" -Jthreads="${THREADS:-20}" -Jramp="${RAMP:-5}" -Jduration="${DURATION:-60}"
