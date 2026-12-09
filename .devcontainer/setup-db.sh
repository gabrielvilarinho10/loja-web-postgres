#!/usr/bin/env bash
set -e

sudo service postgresql start

# Garante senha 'postgres' e criação idempotente do banco loja_web
sudo -u postgres psql -d postgres -c "ALTER USER postgres WITH PASSWORD 'postgres';" >/dev/null
if ! sudo -u postgres psql -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='loja_web'" | grep -q 1; then
  sudo -u postgres createdb -E UTF8 loja_web
fi
