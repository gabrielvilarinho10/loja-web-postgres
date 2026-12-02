<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cadastro - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>

<header class="topo">
    <div class="container topo-conteudo">
        <div>
            <h1>Loja Web</h1>
            <span>Programação para Web I</span>
        </div>

        <nav class="menu">
            <a href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a href="${pageContext.request.contextPath}/carrinho">Carrinho</a>

            <div class="usuario-topo">
                <c:choose>
                    <c:when test="${not empty sessionScope.usuarioLogado}">
                        <span class="usuario-nome">Olá, ${sessionScope.usuarioLogado.nome}</span>
                        <a class="btn-sair" href="${pageContext.request.contextPath}/logout">Sair</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn-entrar" href="${pageContext.request.contextPath}/login">Entrar</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </nav>
    </div>
</header>

<main class="container login-secao">
    <section class="login-card">
        <div class="login-cabecalho">
            <div class="login-icone">&#128100;</div>
            <h2>Criar nova conta</h2>
            <p>Preencha os dados abaixo para se cadastrar.</p>
        </div>

        <c:if test="${not empty erro}">
            <div class="mensagem erro">
                ${erro}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/cadastro" method="post">
            <div class="campo">
                <label for="nome">Nome completo</label>
                <input
                    type="text"
                    id="nome"
                    name="nome"
                    value="${nome}"
                    placeholder="Digite seu nome completo"
                    required>
            </div>

            <div class="campo">
                <label for="email">E-mail</label>
                <input
                    type="email"
                    id="email"
                    name="email"
                    value="${email}"
                    placeholder="Digite seu e-mail"
                    autocomplete="username"
                    required>
            </div>

            <div class="campo">
                <label for="senha">Senha</label>
                <input
                    type="password"
                    id="senha"
                    name="senha"
                    placeholder="Crie uma senha"
                    autocomplete="new-password"
                    required>
            </div>

            <div class="campo">
                <label for="confirmaSenha">Confirmar senha</label>
                <input
                    type="password"
                    id="confirmaSenha"
                    name="confirmaSenha"
                    placeholder="Repita sua senha"
                    autocomplete="new-password"
                    required>
            </div>

            <button class="btn btn-primario btn-bloco" type="submit">
                Cadastrar
            </button>
        </form>

        <div class="login-ajuda">
            <p>Já possui uma conta? <a href="${pageContext.request.contextPath}/login" style="color: #359830; font-weight: bold; text-decoration: none;">Faça login aqui</a></p>
        </div>
    </section>
</main>

<footer>
    <div class="container">
        Programação para Web I
    </div>
</footer>

</body>
</html>
