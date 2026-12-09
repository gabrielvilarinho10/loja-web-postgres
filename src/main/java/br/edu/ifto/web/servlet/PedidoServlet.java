package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.DAOException;
import br.edu.ifto.web.dao.PedidoDAO;
import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(PedidoServlet.class.getName());

    private final transient PedidoDAO pedidoDAO = new PedidoDAO();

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
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        List<Pedido> pedidos = pedidoDAO.listarPorUsuario(usuario.getId());
        request.setAttribute("pedidos", pedidos);

        String confirmadoParam = request.getParameter("confirmado");
        if (confirmadoParam != null && !confirmadoParam.isBlank()) {
            try {
                Integer pedidoId = Integer.valueOf(confirmadoParam);
                pedidos.stream()
                        .filter(p -> pedidoId.equals(p.getId()))
                        .findFirst()
                        .ifPresent(p -> request.setAttribute("pedidoConfirmado", p));
            } catch (NumberFormatException ignored) {
                // Ignora parâmetro inválido na query string.
            }
        }

        request.getRequestDispatcher("/WEB-INF/views/pedidos.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        Map<Integer, ItemCarrinho> carrinho = obterCarrinho(session);

        if (carrinho == null || carrinho.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }

        try {
            Pedido pedidoSalvo = pedidoDAO.salvar(usuario, carrinho.values());
            session.removeAttribute("carrinho");
            response.sendRedirect(request.getContextPath() + "/pedidos?confirmado=" + pedidoSalvo.getId());
        } catch (DAOException | IllegalArgumentException e) {
            LOG.log(Level.SEVERE, e, () -> "Erro ao confirmar pedido do usuário " + usuario.getId());

            int quantidadeTotal = carrinho.values().stream()
                    .mapToInt(ItemCarrinho::getQuantidade)
                    .sum();
            BigDecimal valorTotal = carrinho.values().stream()
                    .map(ItemCarrinho::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            request.setAttribute("erro", "Não foi possível confirmar o pedido. Seu carrinho foi preservado.");
            request.setAttribute("itensCarrinho", carrinho.values());
            request.setAttribute("quantidadeTotal", quantidadeTotal);
            request.setAttribute("valorTotal", valorTotal);
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        }
    }
}
