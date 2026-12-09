#!/usr/bin/env bash
set -e

if [ -f .devcontainer/setup-db.sh ]; then
  bash .devcontainer/setup-db.sh
fi

if [ -n "${CODESPACE_NAME:-}" ] && command -v gh >/dev/null 2>&1; then
  gh codespace ports visibility 8080:public -c "$CODESPACE_NAME" || true
fi

if [ -d /opt/tomcat ]; then
  /opt/tomcat/bin/shutdown.sh >/dev/null 2>&1 || true
  sleep 2
  ./mvnw -B clean package
  rm -rf /opt/tomcat/webapps/ROOT /opt/tomcat/webapps/ROOT.war
  cp target/loja-web-sessao.war /opt/tomcat/webapps/ROOT.war
  /opt/tomcat/bin/startup.sh
  echo "Aplicação recompilada e reiniciada! Logs: tail -f /opt/tomcat/logs/catalina.out"
else
  ./mvnw clean package cargo:run
fi
