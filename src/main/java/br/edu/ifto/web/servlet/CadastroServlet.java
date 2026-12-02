package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.UsuarioDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/cadastro")
public class CadastroServlet extends HttpServlet {
    private final UsuarioDAO repository = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("usuarioLogado") != null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/cadastro.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String nome = request.getParameter("nome");
        String email = request.getParameter("email");
        String senha = request.getParameter("senha");
        String confirmaSenha = request.getParameter("confirmaSenha");

        if (nome != null) {
            nome = nome.trim();
        }
        if (email != null) {
            email = email.trim();
        }

        if (nome == null || nome.isBlank() || email == null || email.isBlank() || senha == null || senha.isBlank()) {
            request.setAttribute("erro", "Todos os campos são obrigatórios.");
            request.setAttribute("nome", nome);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/WEB-INF/views/cadastro.jsp").forward(request, response);
            return;
        }

        if (confirmaSenha != null && !confirmaSenha.equals(senha)) {
            request.setAttribute("erro", "As senhas não coincidem.");
            request.setAttribute("nome", nome);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/WEB-INF/views/cadastro.jsp").forward(request, response);
            return;
        }

        try {
            repository.cadastrar(nome, email, senha);
            response.sendRedirect(request.getContextPath() + "/login?sucesso=true");
        } catch (IllegalArgumentException e) {
            request.setAttribute("erro", e.getMessage());
            request.setAttribute("nome", nome);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/WEB-INF/views/cadastro.jsp").forward(request, response);
        }
    }
}
