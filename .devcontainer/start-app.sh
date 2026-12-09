#!/usr/bin/env bash
set -e

# 1. Garante PostgreSQL ativo e banco loja_web criado
bash .devcontainer/setup-db.sh

# 2. Compila o WAR caso ainda não exista
if [ ! -f target/loja-web-sessao.war ]; then
  ./mvnw -B -q package
fi

# 3. Inicia o Tomcat 9 em segundo plano automaticamente (porta 8080)
if [ -d /opt/tomcat ]; then
  if curl -sf http://localhost:8080/ >/dev/null 2>&1; then
    echo "Loja Web já está em execução em http://localhost:8080/"
    exit 0
  fi

  rm -rf /opt/tomcat/webapps/ROOT /opt/tomcat/webapps/ROOT.war
  cp target/loja-web-sessao.war /opt/tomcat/webapps/ROOT.war
  # Executa em sessão própria (setsid) com descritores fechados para sobreviver ao fim do postStartCommand
  setsid /opt/tomcat/bin/startup.sh </dev/null >/dev/null 2>&1

  for i in $(seq 1 40); do
    if curl -sf http://localhost:8080/ >/dev/null 2>&1; then
      echo "Loja Web iniciada automaticamente em http://localhost:8080/"
      exit 0
    fi
    sleep 1
  done

  echo "Aviso: Tomcat ainda está iniciando. Logs em /opt/tomcat/logs/catalina.out"
fi
