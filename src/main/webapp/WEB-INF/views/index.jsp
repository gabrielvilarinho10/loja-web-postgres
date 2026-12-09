<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Loja Web</title>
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
            <a class="ativo" href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a href="${pageContext.request.contextPath}/carrinho">Carrinho</a>
            <c:if test="${not empty usuarioLogado}">
                <a href="${pageContext.request.contextPath}/pedidos">Pedidos</a>
            </c:if>

            <div class="usuario-topo">
                <c:choose>
                    <c:when test="${not empty usuarioLogado}">
                        <span class="usuario-nome">Olá, <c:out value="${usuarioLogado.nome}"/></span>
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

<main>
    <section class="hero">
        <div class="container">
            <span class="badge">Projeto Java Web</span>
            <h2>Sua loja de equipamentos de informática</h2>
            <p>Projeto didático para praticar Servlets, HttpSession, Filters, Listeners, JSP, EL/JSTL e persistência em PostgreSQL com JDBC.</p>
            <div class="hero-acoes">
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Meu carrinho</a>
            </div>
        </div>
    </section>

    <section class="container secao">
        <h2>Conheça a aplicação</h2>
        <div class="cards">
            <article class="card">
                <h3>Produtos</h3>
                <p>Consulte os equipamentos disponíveis cadastrados no PostgreSQL.</p>
                <a href="${pageContext.request.contextPath}/produtos">Ver produtos &rarr;</a>
            </article>
            <article class="card">
                <h3>Carrinho</h3>
                <p>Adicione produtos e mantenha suas escolhas durante a sessão.</p>
                <a href="${pageContext.request.contextPath}/carrinho">Ver carrinho &rarr;</a>
            </article>
            <article class="card">
                <h3>Pedidos</h3>
                <p>Finalize sua compra com transação JDBC e acompanhe seus pedidos salvos.</p>
                <a href="${pageContext.request.contextPath}/pedidos">Ver pedidos &rarr;</a>
            </article>
        </div>
    </section>
</main>

<footer>
    <div class="container">
        <p class="rodape-titulo">Programação para Web I</p>
        <p class="rodape-info">
            Aplicação iniciada em: <strong><c:out value="${applicationScope.inicioAplicacao}"/></strong>
            &nbsp;|&nbsp;
            Sessões ativas: <strong><c:out value="${applicationScope.sessoesAtivas}"/></strong>
        </p>
    </div>
</footer>
</body>
</html>
