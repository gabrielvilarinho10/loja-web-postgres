<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Produtos - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<header class="topo">
    <div class="container topo-conteudo">
        <div><h1>Loja Web</h1></div>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/">Início</a>
            <a class="ativo" href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a href="${pageContext.request.contextPath}/carrinho">Carrinho</a>
            <a href="${pageContext.request.contextPath}/pedidos">Pedidos</a>

            <div class="usuario-topo">
                <c:choose>
                    <c:when test="${not empty sessionScope.usuarioLogado}">
                        <span class="usuario-nome">Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/></span>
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

<main class="container secao">
    <div class="titulo-pagina">
        <div>
            <h2>Produtos</h2>
            <p>Escolha um produto para adicionar ao seu carrinho.</p>
        </div>
    </div>

    <div class="grade-produtos">
        <c:forEach var="produto" items="${produtos}">
            <article class="produto-card">
                <div class="produto-icone">
                    <c:choose>
                        <c:when test="${produto.id == 1}">&#128187;</c:when>
                        <c:when test="${produto.id == 2}">&#128433;&#65039;</c:when>
                        <c:when test="${produto.id == 3}">&#9000;&#65039;</c:when>
                        <c:when test="${produto.id == 4}">&#128421;&#65039;</c:when>
                        <c:otherwise>&#127911;</c:otherwise>
                    </c:choose>
                </div>
                <h3>${produto.nome}</h3>
                <p class="produto-descricao">${produto.descricao}</p>
                <strong class="preco">R$ <fmt:formatNumber value="${produto.preco}" minFractionDigits="2" maxFractionDigits="2"/></strong>
                <form action="${pageContext.request.contextPath}/carrinho/itens" method="post">
                    <input type="hidden" name="id" value="${produto.id}">
                    <button class="btn btn-primario btn-bloco" type="submit">Adicionar ao carrinho</button>
                </form>
            </article>
        </c:forEach>
    </div>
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
