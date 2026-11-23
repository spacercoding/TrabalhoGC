#!/usr/bin/env bash
set -euo pipefail

# Script didático: simula vários usuários fazendo requisições ao mesmo tempo.
BASE_URL="${BASE_URL:-http://localhost:8080}"
USERS="${USERS:-20}"
DURATION="${DURATION:-900}"
INTERVAL="${INTERVAL:-1}"

echo "Simulando $USERS usuários em $BASE_URL por ${DURATION}s (${USERS} processos)"

END=$((SECONDS + DURATION))

simulate_user() {
  local user_id="$1"
  local correlation_id="carga-multi-usuario-${user_id}"

  while (( SECONDS < END)); do
    # Sorteia uma das três rotas para representar usuários com comportamentos diferentes.
    local route=$((RANDOM % 10))

    if (( route < 4)); then
      curl --max-time 5 -sS -o /dev/null \
        -H "X-Correlation-ID: ${correlation_id}" \
        "${BASE_URL}/saldo" || true
    elif (( route < 7)); then
      curl --max-time 5 -sS -o /dev/null \
        -H "X-Correlation-ID: ${correlation_id}" \
        "${BASE_URL}/extrato" || true
    else
      curl --max-time 5 -sS -o /dev/null \
        -H "X-Correlation-ID: ${correlation_id}" \
        -H "Content-Type: application/json" \
        -d '{"valor":25.50}' \
        "${BASE_URL}/pix" || true
    fi

    sleep "$INTERVAL"
  done
}

# Inicia um processo leve para representar cada usuário.
for ((user = 1; user <= USERS; user++)); do
  simulate_user "$user" &
done

# Aguarda todos os usuários terminarem antes de encerrar o script.
wait

echo "Carga finalizada."
