#!/usr/bin/env bash
set -euo pipefail
mkdir -p load-tests/results
docker compose run --rm jmeter -n -t /tests/bad-http-inside-transaction.jmx -l /results/bad-http-inside-transaction.jtl -Jthreads="${THREADS:-50}" -Jramp="${RAMP:-10}" -Jduration="${DURATION:-120}"
