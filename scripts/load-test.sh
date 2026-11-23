#!/usr/bin/env bash
set -e

BASE_URL="${BASE_URL:-http://localhost:8080}"
DURATION="${DURATION:-60}"
INTERVAL="${INTERVAL:-0.5}"

echo "Chamando $BASE_URL por ${DURATION}s..."
END=$((SECONDS + DURATION))

while (( SECONDS < END)); do
  curl -sS -o /dev/null -H "X-Correlation-ID: carga-bash" "$BASE_URL/saldo" || true
  curl -sS -o /dev/null -H "X-Correlation-ID: carga-bash" "$BASE_URL/extrato" || true
  curl -sS -o /dev/null -H 'Content-Type: application/json' \
    -H "X-Correlation-ID: carga-bash" \
    -d '{"valor":25.50}' "$BASE_URL/pix" || true
  sleep "$INTERVAL"
done
