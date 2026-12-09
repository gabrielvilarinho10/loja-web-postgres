#!/usr/bin/env bash
set -e

if [ -f .devcontainer/setup-db.sh ]; then
  bash .devcontainer/setup-db.sh
fi

if [ -n "${CODESPACE_NAME:-}" ] && command -v gh >/dev/null 2>&1; then
  echo "Configurando porta 8080 como pública no GitHub Codespaces..."
  gh codespace ports visibility 8080:public -c "$CODESPACE_NAME" || true
fi

./mvnw clean package cargo:run
