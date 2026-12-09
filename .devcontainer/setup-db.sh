#!/usr/bin/env bash
set -e

sudo service postgresql start

# Usa sudo como root + su (o sudoers do devcontainer libera NOPASSWD para root, mas pede senha em sudo -u postgres)
sudo su - postgres -c "psql -d postgres -c \"ALTER USER postgres WITH PASSWORD 'postgres';\"" >/dev/null
if ! sudo su - postgres -c "psql -d postgres -tAc \"SELECT 1 FROM pg_database WHERE datname='loja_web'\"" | grep -q 1; then
  sudo su - postgres -c "createdb -E UTF8 loja_web"
fi
