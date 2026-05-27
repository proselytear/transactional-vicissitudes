#!/usr/bin/env bash
set -euo pipefail
mkdir -p load-tests/results
docker compose run --rm jmeter -n -t /tests/requires-new-pressure.jmx -l /results/requires-new-pressure.jtl -Jthreads="${THREADS:-50}" -Jramp="${RAMP:-10}" -Jduration="${DURATION:-120}"
