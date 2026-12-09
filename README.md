# Loja Web — E-commerce Java Web com PostgreSQL

**Aluno:** Gabriel Victor Silva Vilarinho  
**Disciplina:** Programação para Web I — IFTO

## Descrição do projeto

Aplicação Web de comércio eletrônico de equipamentos de informática desenvolvida com **Java EE 8 (Servlets 4.0, JSP, EL/JSTL)**, **HttpSession**, **Servlet Filters**, **Listeners** e persistência em **PostgreSQL via JDBC (padrão DAO)**.

### Principais recursos implementados

- **Banco de dados PostgreSQL** com as tabelas `usuario`, `produto`, `pedido` e `pedido_item` (com chaves estrangeiras e script idempotente em `src/main/resources/db/schema.sql`).
- **Camada DAO (JDBC puro):** `ConnectionFactory`, `UsuarioDAO`, `ProdutoDAO` e `PedidoDAO` (gravação de pedido e itens em transação única com `commit()` e `rollback()` em erro).
- **Sessão (`HttpSession`):** mantém `usuarioLogado` e `carrinho`; limpa o carrinho somente após a confirmação bem-sucedida do pedido.
- **Servlet Filters (ordenados no `web.xml`):**
  1. `EncodingFilter` (`/*`) — configura UTF-8 em todas as requisições e respostas.
  2. `AutenticacaoFilter` (`/produtos`, `/carrinho`, `/carrinho/*`, `/checkout`, `/pedidos`, `/pedidos/*`) — verifica `usuarioLogado` sem criar sessão e redireciona para `/login` quando não autenticado, mantendo públicos `/`, `/login`, `/cadastro`, `/logout` e `/assets/*`.
- **Listeners:**
  - `AplicacaoListener` (`ServletContextListener`) — registra `inicioAplicacao` no `ServletContext`, testa a conexão com o PostgreSQL na inicialização e aplica `db/schema.sql`.
  - `SessaoListener` (`HttpSessionListener`) — mantém o contador thread-safe `sessoesAtivas` no `ServletContext`.
- **Página principal e rodapé:** exibe `Olá, Nome do Usuário` quando autenticado e apresenta no rodapé `Aplicação iniciada em: ...` e `Sessões ativas: ...`.
- **Fechamento de pedido (`/checkout` e `/pedidos`):** revisão do cliente, itens, quantidades, subtotais e total antes de confirmar e gravar no PostgreSQL.

---

## Credenciais de teste

Os usuários abaixo são criados automaticamente na inicialização da aplicação:

| Perfil / Nome | E-mail | Senha |
|---|---|---|
| Administrador | `admin@test.com` | `admin123` |
| Carlos Lima | `carlos.lima@email.com` | `123456` |
| Ana Beatriz Santos | `ana.beatriz@email.com` | `123456` |

Também é possível cadastrar novos usuários em `/cadastro`.

---

## Endpoints principais

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/` | Público | Página inicial (saudação do usuário e informações dos Listeners no rodapé) |
| `GET` / `POST` | `/login` | Público | Formulário e autenticação via `UsuarioDAO` (PostgreSQL) |
| `GET` / `POST` | `/cadastro` | Público | Cadastro de novo usuário no PostgreSQL |
| `GET` / `POST` | `/logout` | Público | Invalida a sessão e redireciona para `/` |
| `GET` | `/assets/*` | Público | Arquivos estáticos (CSS) |
| `GET` | `/produtos` | Protegido | Lista produtos ativos cadastrados no PostgreSQL (`ProdutoDAO`) |
| `GET` | `/carrinho` | Protegido | Exibe itens e totais do carrinho na `HttpSession` |
| `DELETE` | `/carrinho` | Protegido | Limpa o carrinho da sessão |
| `POST` | `/carrinho/itens` | Protegido | Adiciona produto (`id`) ao carrinho na sessão |
| `DELETE` | `/carrinho/itens?id={id}` | Protegido | Remove um produto específico do carrinho |
| `GET` | `/checkout` | Protegido | Tela de revisão e fechamento do pedido |
| `POST` | `/pedidos` | Protegido | Confirma o pedido em transação JDBC (`pedido` + `pedido_item`) e limpa o carrinho |
| `GET` | `/pedidos` | Protegido | Exibe confirmação do pedido recém-criado e histórico de pedidos do usuário |

---

## Como executar no GitHub Codespaces (recomendado)

O projeto possui configuração pronta em `.devcontainer/` com **Java 21**, **Maven**, **PostgreSQL** (iniciado e configurado automaticamente), cliente `psql`, **Docker** e **GitHub CLI (`gh`)**.

### 1. Abrir o Codespace

1. Acesse o repositório no GitHub.
2. Clique em **Code → Codespaces → Create codespace on main**.
3. Aguarde a criação do ambiente:
   - O serviço do **PostgreSQL** inicia automaticamente com o banco `loja_web` (usuário `postgres` / senha `postgres`).
   - O `postCreateCommand` dá permissão aos scripts e pré-compila o projeto (`./mvnw -B package`).

### 2. Iniciar a aplicação Java Web (Tomcat 9)

No terminal do Codespaces, execute:

```bash
./start-codespaces.sh
```

*(Ou manualmente: `./mvnw clean package cargo:run`)*

Aguarde aparecer no terminal a mensagem indicando que o servidor está pronto (`Press Ctrl-C to stop the container...`). A aplicação é publicada na raiz (`/`) na porta **8080**, testa a conexão com o PostgreSQL e cria automaticamente as tabelas e os dados iniciais.

### 3. Configurar a porta 8080 como pública e acessar

1. Abra a aba **Ports** (Portas) no painel inferior do Codespaces.
2. Localize a porta **8080 (`Loja Web (Tomcat)`)**.
3. Caso não esteja pública, clique com o botão direito na linha da porta **8080** → **Port Visibility** → **Public** (ou execute no terminal: `gh codespace ports visibility 8080:public -c "$CODESPACE_NAME"`).
4. Clique no ícone de globo / endereço encaminhado (`https://<nome-do-codespace>-8080.app.github.dev`) para abrir a aplicação no navegador e compartilhar a URL pública.

---

## Como testar o fechamento do pedido (e demais fluxos)

1. **Proteção de rotas sem login:** sem estar logado, acesse `/produtos`, `/carrinho`, `/checkout` ou `/pedidos` — o `AutenticacaoFilter` deve redirecionar para `/login`. Confirme que `/`, `/login` e `/assets/css/style.css` continuam públicos.
2. **Login inválido e válido:**
   - Em `/login`, tente uma senha errada e confirme a mensagem de erro.
   - Entre com `admin@test.com` / `admin123` (ou `carlos.lima@email.com` / `123456`).
   - Na página inicial (`/`), confirme a exibição de `Olá, Administrador` e o incremento de `Sessões ativas` no rodapé.
3. **Produtos e carrinho:**
   - Acesse `/produtos` (carregados do PostgreSQL) e adicione um ou mais itens ao carrinho.
   - Em `/carrinho`, verifique quantidades, subtotais e total.
4. **Checkout e confirmação:**
   - Clique em **Finalizar compra** (`GET /checkout`).
   - Confira nome e e-mail do usuário autenticado, tabela de itens, quantidades, subtotais e valor total.
   - Clique em **Confirmar pedido** (`POST /pedidos`).
   - Confirme a mensagem de sucesso em `/pedidos` e verifique em `/carrinho` que o carrinho ficou vazio.
5. **Verificar persistência no PostgreSQL (no terminal do Codespaces):**

```bash
psql -c "SELECT * FROM pedido;"
psql -c "SELECT * FROM pedido_item;"
```

6. **Logout e contador de sessões:** clique em **Sair** (`/logout`) e verifique no rodapé da página inicial que o contador `Sessões ativas` foi decrementado.

---

## Outras formas de execução

### Opção 2: Docker Compose local

Requer [Docker Desktop](https://www.docker.com/products/docker-desktop/) aberto.

```bash
docker compose up --build
```

Acesse: <http://localhost:8080>

Comandos úteis:

```bash
docker compose down      # para e remove os contêineres
docker compose down -v   # remove também o volume de dados do banco
docker compose exec db psql -U postgres -d loja_web -c "SELECT * FROM pedido;"
docker compose exec db psql -U postgres -d loja_web -c "SELECT * FROM pedido_item;"
```

### Opção 3: Terminal da IDE (PostgreSQL local)

Pré-requisitos: JDK 21+ e PostgreSQL em execução em `localhost:5432`.

1. Crie o banco na primeira execução:

```powershell
psql -U postgres -h localhost -c "CREATE DATABASE loja_web ENCODING 'UTF8';"
```

2. Ajuste `src/main/resources/db.properties` se o usuário/senha forem diferentes de `postgres`/`postgres` (ou defina `DB_URL`, `DB_USER` e `DB_PASSWORD`).
3. Compile e inicie o servidor:

```powershell
# Windows (PowerShell/CMD)
.\mvnw.cmd clean package cargo:run

# Linux / macOS / Git Bash
./mvnw clean package cargo:run
```

4. Acesse: <http://localhost:8080/>

---

## Estrutura do banco e classes principais

```text
src/main/
├── java/br/edu/ifto/web/
│   ├── dao/       ConnectionFactory, DAOException, UsuarioDAO, ProdutoDAO, PedidoDAO
│   ├── filter/    EncodingFilter, AutenticacaoFilter
│   ├── listener/  AplicacaoListener, SessaoListener
│   ├── model/     Usuario, Produto, ItemCarrinho, Pedido, PedidoItem
│   └── servlet/   HomeServlet, LoginServlet, LogoutServlet, CadastroServlet,
│                  ProdutoServlet, CarrinhoServlet, CarrinhoItemServlet,
│                  CheckoutServlet, PedidoServlet
├── resources/
│   ├── db.properties
│   └── db/schema.sql
└── webapp/
    ├── assets/css/style.css
    └── WEB-INF/
        ├── web.xml
        └── views/ (index.jsp, login.jsp, cadastro.jsp, produtos.jsp,
                    carrinho.jsp, checkout.jsp, pedidos.jsp)
```
