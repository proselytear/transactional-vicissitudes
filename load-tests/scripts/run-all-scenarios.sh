#!/usr/bin/env bash
set -euo pipefail
mkdir -p load-tests/results
docker compose run --rm jmeter -n -t /tests/all-scenarios.jmx -l /results/all-scenarios.jtl -Jthreads="${THREADS:-50}" -Jramp="${RAMP:-10}" -Jduration="${DURATION:-120}"
