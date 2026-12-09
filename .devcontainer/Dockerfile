FROM mcr.microsoft.com/devcontainers/java:1-21-bookworm

RUN rm -f /etc/apt/sources.list.d/yarn* \
    && apt-get update \
    && apt-get install -y --no-install-recommends postgresql postgresql-client \
    && rm -rf /var/lib/apt/lists/* \
    && service postgresql start \
    && su - postgres -c "psql -d postgres -c \"ALTER USER postgres WITH PASSWORD 'postgres';\"" \
    && su - postgres -c "createdb -E UTF8 loja_web" \
    && service postgresql stop
