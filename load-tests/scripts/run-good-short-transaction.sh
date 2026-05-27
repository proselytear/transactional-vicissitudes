#!/usr/bin/env bash
set -euo pipefail
mkdir -p load-tests/results
docker compose run --rm jmeter -n -t /tests/good-short-transaction.jmx -l /results/good-short-transaction.jtl -Jthreads="${THREADS:-50}" -Jramp="${RAMP:-10}" -Jduration="${DURATION:-120}"
