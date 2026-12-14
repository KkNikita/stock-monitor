#!/usr/bin/env bash
# Builds the Docker image and starts Stock Monitor in one step.
#
#   ./run.sh              -> http://localhost:8080
#   PORT=9090 ./run.sh    -> http://localhost:9090
#
# Stop it with: docker rm -f stock-monitor
set -euo pipefail
cd "$(dirname "$0")"

PORT="${PORT:-8080}"

echo "Building image..."
docker build -t stock-monitor .

# Replace a previous container, if there is one
docker rm -f stock-monitor >/dev/null 2>&1 || true

echo "Starting container..."
docker run -d --name stock-monitor -p "${PORT}:8080" stock-monitor >/dev/null

# Wait until the app answers (up to about 60 seconds)
if command -v curl >/dev/null 2>&1; then
  for _ in $(seq 1 60); do
    if curl -sf "http://localhost:${PORT}/api/watchlist" >/dev/null 2>&1; then
      echo "Stock Monitor is running at http://localhost:${PORT}"
      echo "Logs: docker logs -f stock-monitor    Stop: docker rm -f stock-monitor"
      exit 0
    fi
    sleep 1
  done
  echo "The app did not answer within 60 seconds. Check the logs: docker logs stock-monitor" >&2
  exit 1
fi

echo "Stock Monitor is starting at http://localhost:${PORT} (give it a few seconds)"
echo "Logs: docker logs -f stock-monitor    Stop: docker rm -f stock-monitor"
