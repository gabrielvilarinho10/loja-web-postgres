# Loja Web — projeto inicial

Projeto-base da atividade prática de Programação para Web I.

## Objetivo

Implementar uma pequena loja Web usando Java EE 8, Servlets, HttpSession, JSP, EL/JSTL e endpoints orientados a recursos.

## Importante

Os arquivos Java fornecidos são apenas esqueletos e não possuem a implementação da atividade.
As páginas JSP possuem conteúdo estático propositalmente. O aluno deverá substituir os dados fixos por dados enviados pelos Servlets e acessados com Expression Language/JSTL.

## Endpoints esperados

- GET `/produtos`
- GET `/carrinho`
- POST `/carrinho/itens`
- DELETE `/carrinho/itens?id={id}`
- DELETE `/carrinho`

## Restrições

- O carrinho deve ser mantido em `HttpSession`.
- O atributo da sessão deve se chamar `carrinho`.
- Não usar Scriptlets nas JSPs.
- Não usar variável `static` para armazenar carrinhos.
- Identificadores específicos devem ser enviados por query string quando aplicável.

## Banco de dados (PostgreSQL)

Produtos e usuários ficam salvos no PostgreSQL e são acessados via JDBC. O carrinho continua na `HttpSession`, como pedem as restrições.

### 1. Criar o banco

```sql
CREATE DATABASE loja_web ENCODING 'UTF8';
```

### 2. Configurar o acesso

Edite `src/main/resources/db.properties`:

```properties
db.url=jdbc:postgresql://localhost:5432/loja_web
db.user=postgres
db.password=postgres
```

Você também pode sobrescrever esses valores com as variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`.

### 3. Tabelas e dados iniciais

Quando a aplicação sobe, o `DatabaseInitializer` executa `src/main/resources/db/schema.sql`. Ele cria as tabelas `produto` e `usuario` e insere os 5 produtos e os 3 usuários iniciais (`admin@test.com` / `admin123`, `carlos.lima@email.com` / `123456` e `ana.beatriz@email.com` / `123456`). O script pode ser executado mais de uma vez sem duplicar nada, e também pode ser rodado à mão no `psql` ou no pgAdmin.

### Estrutura de acesso a dados

| Classe | Função |
|---|---|
| `dao.ConnectionFactory` | Abre conexões JDBC com o PostgreSQL |
| `dao.ProdutoDAO` | `listarTodos()`, `buscarPorId(id)` |
| `dao.UsuarioDAO` | `buscarPorEmail`, `autenticar`, `cadastrar`, ... |
| `dao.DatabaseInitializer` | Cria o esquema na inicialização (`@WebListener`) |

## Como executar

O projeto pode ser aberto de duas formas:

- **Opção 1: Docker.** É a mais simples, porque o PostgreSQL e o Tomcat sobem sozinhos e não é preciso instalar nada além do Docker.
- **Opção 2: Terminal da IDE.** Usa um PostgreSQL instalado no computador e o Maven Wrapper.

## Opção 1: Executar com Docker

### Conceitos trabalhados

- PostgreSQL com Docker
- JDBC
- ConnectionFactory
- DAO
- Servlet + JSP + banco

### Pré-requisito

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) instalado e aberto (`docker --version`)

### Como executar

No terminal da IDE, dentro da pasta do projeto:

```bash
docker compose up --build
```

Acesse:

```text
http://localhost:8080
```

Para parar e remover os contêineres:

```bash
docker compose down
```

Para remover também o volume do banco (apaga todos os dados e recria tudo do zero na próxima execução):

```bash
docker compose down -v
```

Login padrão: `admin@test.com` / `admin123` (também existem `carlos.lima@email.com` / `123456` e `ana.beatriz@email.com` / `123456`).

### O que o Docker sobe

| Serviço | Imagem | Porta no computador | Descrição |
|---|---|---|---|
| `db` | `postgres:16-alpine` | `5433` | Banco `loja_web` (usuário `postgres`, senha `postgres`) |
| `app` | `tomcat:9.0-jdk21-temurin` | `8080` | Aplicação compilada pelo `Dockerfile` e publicada como `ROOT` |

> A aplicação só inicia depois que o PostgreSQL estiver pronto (healthcheck). As tabelas e os dados iniciais são criados automaticamente.

### Comandos úteis com Docker

| Comando | O que faz |
|---|---|
| `docker compose up --build -d` | Sobe em segundo plano e libera o terminal |
| `docker compose logs -f app` | Mostra os logs do Tomcat em tempo real |
| `docker compose ps` | Lista os contêineres em execução |
| `docker compose exec db psql -U postgres -d loja_web` | Abre o `psql` dentro do contêiner do banco |
| `docker compose exec db psql -U postgres -d loja_web -c "SELECT * FROM usuario;"` | Lista os usuários cadastrados |

Para conectar pelo pgAdmin ou DBeaver: host `localhost`, porta `5433`, banco `loja_web`, usuário `postgres`, senha `postgres`.

## Opção 2: Iniciar o projeto pelo terminal da IDE

Abra o terminal integrado da IDE (no VS Code: **Terminal → Novo Terminal** ou `` Ctrl+` ``). Ele já abre na pasta raiz do projeto, onde fica o `pom.xml`.

### Pré-requisitos

- JDK 21 ou superior (`java -version`)
- PostgreSQL rodando em `localhost:5432` (`psql --version`)
- Maven não precisa estar instalado, porque o projeto usa o Maven Wrapper (`mvnw`)

### Passo 1: Criar o banco de dados (só na primeira vez)

```powershell
psql -U postgres -h localhost -c "CREATE DATABASE loja_web ENCODING 'UTF8';"
```

> Se o `psql` não for reconhecido, crie o banco pelo pgAdmin ou use o caminho completo, por exemplo
> `& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -U postgres -h localhost -c "CREATE DATABASE loja_web ENCODING 'UTF8';"`

### Passo 2: (Opcional) Informar as credenciais do banco

Este passo só é necessário se o usuário ou a senha forem diferentes dos que estão em `db.properties`.

**PowerShell (Windows):**

```powershell
$env:DB_URL      = "jdbc:postgresql://localhost:5432/loja_web"
$env:DB_USER     = "postgres"
$env:DB_PASSWORD = "sua_senha"
```

**CMD (Windows):**

```cmd
set DB_URL=jdbc:postgresql://localhost:5432/loja_web
set DB_USER=postgres
set DB_PASSWORD=sua_senha
```

**Bash (Linux/macOS/Git Bash):**

```bash
export DB_URL=jdbc:postgresql://localhost:5432/loja_web
export DB_USER=postgres
export DB_PASSWORD=sua_senha
```

### Passo 3: Compilar e iniciar o servidor (Tomcat 9)

**PowerShell / CMD (Windows):**

```powershell
.\mvnw.cmd clean package cargo:run
```

**Bash (Linux/macOS/Git Bash):**

```bash
chmod +x mvnw   # só na primeira vez
./mvnw clean package cargo:run
```

Na primeira execução, o Maven baixa as dependências e o Tomcat 9, o que pode levar alguns minutos.
O servidor está pronto quando aparecer no terminal a mensagem `Press Ctrl-C to stop the container...`.

### Passo 4: Acessar a aplicação

Abra no navegador: <http://localhost:8080/loja-web-sessao/>

Usuários de teste: `admin@test.com` / `admin123`, `carlos.lima@email.com` / `123456` e `ana.beatriz@email.com` / `123456`.

### Parar o servidor

Pressione `Ctrl+C` no terminal onde o servidor está rodando.

### Outros comandos úteis

| Comando (Windows) | O que faz |
|---|---|
| `.\mvnw.cmd clean package` | Só compila e gera o `target/loja-web-sessao.war` |
| `.\mvnw.cmd cargo:run` | Inicia o Tomcat com o último `.war` gerado |
| `.\mvnw.cmd clean` | Apaga a pasta `target` |
| `psql -U postgres -h localhost -d loja_web -c "SELECT * FROM usuario;"` | Lista os usuários cadastrados no banco |
| `psql -U postgres -h localhost -d loja_web -c "SELECT * FROM produto;"` | Lista os produtos do banco |

No Linux/macOS, troque `.\mvnw.cmd` por `./mvnw`.
