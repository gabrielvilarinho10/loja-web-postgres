package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.ItemCarrinho;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @SuppressWarnings("unchecked")
    private Map<Integer, ItemCarrinho> obterCarrinho(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Map<Integer, ItemCarrinho> carrinho = obterCarrinho(session);

        if (carrinho == null || carrinho.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }

        int quantidadeTotal = carrinho.values().stream()
                .mapToInt(ItemCarrinho::getQuantidade)
                .sum();

        BigDecimal valorTotal = carrinho.values().stream()
                .map(ItemCarrinho::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        request.setAttribute("itensCarrinho", carrinho.values());
        request.setAttribute("quantidadeTotal", quantidadeTotal);
        request.setAttribute("valorTotal", valorTotal);
        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }
}
