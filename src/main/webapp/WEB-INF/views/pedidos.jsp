<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Meus Pedidos - Loja Web</title>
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
            <a href="${pageContext.request.contextPath}/carrinho">Carrinho</a>
            <a class="ativo" href="${pageContext.request.contextPath}/pedidos">Pedidos</a>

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
            <h2>Meus pedidos</h2>
            <p>Acompanhe seus pedidos registrados no banco de dados.</p>
        </div>
        <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
    </div>

    <c:if test="${not empty pedidoConfirmado}">
        <div class="mensagem sucesso">
            <strong>Pedido #${pedidoConfirmado.id} confirmado com sucesso!</strong>
            Seu carrinho foi limpo e os itens foram gravados no banco de dados em ${pedidoConfirmado.dataHoraFormatada}
            (Total: R$ <fmt:formatNumber value="${pedidoConfirmado.total}" minFractionDigits="2" maxFractionDigits="2"/>).
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty pedidos}">
            <div class="aviso">
                <strong>Você ainda não possui pedidos realizados.</strong>
                Adicione produtos ao carrinho para realizar sua primeira compra.
            </div>
        </c:when>
        <c:otherwise>
            <c:forEach var="pedido" items="${pedidos}">
                <section class="card checkout-card">
                    <div class="pedido-cabecalho">
                        <h3>Pedido #${pedido.id}</h3>
                        <span class="pedido-data">${pedido.dataHoraFormatada}</span>
                    </div>

                    <table class="tabela-itens">
                        <thead>
                            <tr>
                                <th>Produto</th>
                                <th>Quantidade</th>
                                <th>Preço unitário</th>
                                <th>Subtotal</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${pedido.itens}">
                                <tr>
                                    <td><c:out value="${item.produtoNome}"/></td>
                                    <td>${item.quantidade}</td>
                                    <td>R$ <fmt:formatNumber value="${item.precoUnitario}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                    <td>R$ <fmt:formatNumber value="${item.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>

                    <p class="checkout-total">
                        <strong>Total do pedido:</strong>
                        R$ <fmt:formatNumber value="${pedido.total}" minFractionDigits="2" maxFractionDigits="2"/>
                    </p>
                </section>
            </c:forEach>
        </c:otherwise>
    </c:choose>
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
