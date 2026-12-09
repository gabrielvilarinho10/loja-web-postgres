package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos usuários armazenados no PostgreSQL (tabela {@code usuario}).
 */
public class UsuarioDAO {
    /** Código SQLSTATE do PostgreSQL para violação de restrição UNIQUE. */
    private static final String UNIQUE_VIOLATION = "23505";

    private static final String SQL_LISTAR_TODOS =
            "SELECT id, nome, email, senha, ativo FROM usuario ORDER BY id";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, nome, email, senha, ativo FROM usuario WHERE id = ?";
    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, nome, email, senha, ativo FROM usuario WHERE LOWER(email) = LOWER(?)";
    private static final String SQL_INSERIR =
            "INSERT INTO usuario (nome, email, senha, ativo) VALUES (?, ?, ?, TRUE) RETURNING id";

    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement ps = conexao.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
            return usuarios;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar usuários.", e);
        }
    }

    public Optional<Usuario> buscarPorId(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement ps = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o usuário " + id + ".", e);
        }
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement ps = conexao.prepareStatement(SQL_BUSCAR_POR_EMAIL)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar usuário por e-mail.", e);
        }
    }

    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return Optional.empty();
        }
        return buscarPorEmail(email)
                .filter(Usuario::isAtivo)
                .filter(u -> senha.equals(u.getSenha()));
    }

    public Usuario cadastrar(String nome, String email, String senha) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O e-mail é obrigatório.");
        }
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória.");
        }
        if (buscarPorEmail(email).isPresent()) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }

        String nomeLimpo = nome.trim();
        String emailLimpo = email.trim();

        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement ps = conexao.prepareStatement(SQL_INSERIR)) {
            ps.setString(1, nomeLimpo);
            ps.setString(2, emailLimpo);
            ps.setString(3, senha);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Usuario(rs.getInt(1), nomeLimpo, emailLimpo, senha, true);
            }
        } catch (SQLException e) {
            // Outro cadastro com o mesmo e-mail pode ter ocorrido entre a verificação e o INSERT.
            if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
                throw new IllegalArgumentException("Este e-mail já está cadastrado.");
            }
            throw new DAOException("Erro ao cadastrar usuário.", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha"),
                rs.getBoolean("ativo"));
    }
}
