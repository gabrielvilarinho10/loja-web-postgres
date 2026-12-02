# =============================================================
# Etapa 1: compila o projeto e gera o .war com Maven
# =============================================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Baixa as dependências antes de copiar o código para aproveitar o cache do Docker
COPY pom.xml .
RUN mvn -B -q dependency:resolve

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# =============================================================
# Etapa 2: executa a aplicação no Tomcat 9 (Java EE 8 / javax.servlet)
# =============================================================
FROM tomcat:9.0-jdk21-temurin

# Publica como ROOT para a aplicação responder em http://localhost:8080/
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/loja-web-sessao.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
