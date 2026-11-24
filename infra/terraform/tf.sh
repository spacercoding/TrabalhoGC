#!/usr/bin/env bash
# Helper script para executar o Terraform diretamente via Docker (sem necessidade de instalar na máquina)
set -e

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$DIR/../.." && pwd)"

docker run --rm \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v "$ROOT_DIR":/project \
  -w /project/infra/terraform \
  hashicorp/terraform:latest "$@"
