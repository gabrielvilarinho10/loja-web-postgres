FROM mcr.microsoft.com/devcontainers/java:1-21-bookworm

RUN rm -f /etc/apt/sources.list.d/yarn* \
    && apt-get update \
    && apt-get install -y --no-install-recommends postgresql postgresql-client \
    && rm -rf /var/lib/apt/lists/* \
    && service postgresql start \
    && su - postgres -c "psql -d postgres -c \"ALTER USER postgres WITH PASSWORD 'postgres';\"" \
    && su - postgres -c "createdb -E UTF8 loja_web" \
    && service postgresql stop \
    && mkdir -p /opt/tomcat \
    && curl -fsSL https://archive.apache.org/dist/tomcat/tomcat-9/v9.0.89/bin/apache-tomcat-9.0.89.tar.gz \
       | tar -xz -C /opt/tomcat --strip-components=1 \
    && rm -rf /opt/tomcat/webapps/* \
    && chown -R vscode:vscode /opt/tomcat
