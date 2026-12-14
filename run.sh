#!/usr/bin/env bash
# Builds the app image and starts Stock Monitor and PostgreSQL with Docker Compose.
#
#   ./run.sh              -> http://localhost:8080
#   PORT=9090 ./run.sh    -> http://localhost:9090
#
# Stop it with: docker compose down      (add -v to also delete the stored watchlist)
set -euo pipefail
cd "$(dirname "$0")"

export PORT="${PORT:-8080}"

docker compose up --build -d

# Wait until the app answers (up to about 60 seconds)
if command -v curl >/dev/null 2>&1; then
  for _ in $(seq 1 60); do
    if curl -sf "http://localhost:${PORT}/api/watchlist" >/dev/null 2>&1; then
      echo "Stock Monitor is running at http://localhost:${PORT}"
      echo "Logs: docker compose logs -f app    Stop: docker compose down"
      exit 0
    fi
    sleep 1
  done
  echo "The app did not answer within 60 seconds. Check the logs: docker compose logs app" >&2
  exit 1
fi

echo "Stock Monitor is starting at http://localhost:${PORT} (give it a few seconds)"
echo "Logs: docker compose logs -f app    Stop: docker compose down"
