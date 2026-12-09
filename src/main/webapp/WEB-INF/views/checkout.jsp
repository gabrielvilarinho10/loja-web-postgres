<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Finalizar Pedido - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>

<header class="topo">
    <div class="container topo-conteudo">
        <div>
            <h1>Loja Web</h1>
        </div>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a class="ativo" href="${pageContext.request.contextPath}/carrinho">Carrinho</a>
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
            <h2>Finalizar pedido</h2>
            <p>Confira os dados antes de confirmar a compra.</p>
        </div>
    </div>

    <c:if test="${not empty erro}">
        <div class="mensagem erro">
            <c:out value="${erro}"/>
        </div>
    </c:if>

    <section class="card checkout-card">
        <h3>Cliente</h3>
        <p><strong>Nome:</strong> <c:out value="${sessionScope.usuarioLogado.nome}"/></p>
        <p><strong>E-mail:</strong> <c:out value="${sessionScope.usuarioLogado.email}"/></p>
    </section>

    <section class="card checkout-card">
        <h3>Itens do pedido</h3>

        <table class="tabela-itens">
            <thead>
                <tr>
                    <th>Produto</th>
                    <th>Quantidade</th>
                    <th>Preço</th>
                    <th>Subtotal</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${itensCarrinho}">
                    <tr>
                        <td><c:out value="${item.produto.nome}"/></td>
                        <td>${item.quantidade}</td>
                        <td>R$ <fmt:formatNumber value="${item.produto.preco}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td>R$ <fmt:formatNumber value="${item.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <p class="checkout-total">
            <strong>Total do pedido (${quantidadeTotal} ${quantidadeTotal == 1 ? 'item' : 'itens'}):</strong>
            R$ <fmt:formatNumber value="${valorTotal}" minFractionDigits="2" maxFractionDigits="2"/>
        </p>
    </section>

    <div class="acoes-checkout">
        <form action="${pageContext.request.contextPath}/pedidos" method="post">
            <button class="btn btn-primario" type="submit">
                Confirmar pedido
            </button>
        </form>
        <a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Voltar ao carrinho</a>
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
