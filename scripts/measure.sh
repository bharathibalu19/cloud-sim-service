#!/usr/bin/env bash
# Collect real numbers for your README / resume. Run after: docker build -t cloud-sim-service:1.0 .
set -euo pipefail
echo "== Unit tests =="; ./scripts/build.sh test | tail -1
echo "== Docker image size =="; docker images cloud-sim-service:1.0 --format "{{.Size}}"
echo "== Container startup time (until /health responds) =="
docker rm -f cs-measure >/dev/null 2>&1 || true
START=$(date +%s.%N)
docker run -d --name cs-measure -p 8080:8080 cloud-sim-service:1.0 >/dev/null
until curl -sf http://localhost:8080/health >/dev/null; do sleep 0.1; done
END=$(date +%s.%N)
printf "Ready in %.1f seconds\n" "$(echo "$END - $START" | bc)"
docker rm -f cs-measure >/dev/null
