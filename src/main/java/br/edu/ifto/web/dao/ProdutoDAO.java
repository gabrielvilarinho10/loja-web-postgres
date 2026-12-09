package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos produtos armazenados no PostgreSQL (tabela {@code produto}).
 */
public class ProdutoDAO {
    private static final String SQL_LISTAR_TODOS =
            "SELECT id, nome, descricao, preco, ativo FROM produto WHERE ativo = TRUE ORDER BY id";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, nome, descricao, preco, ativo FROM produto WHERE id = ? AND ativo = TRUE";

    public List<Produto> listarTodos() {
        List<Produto> produtos = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement ps = conexao.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                produtos.add(mapear(rs));
            }
            return produtos;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar produtos.", e);
        }
    }

    public Optional<Produto> buscarPorId(Integer id) {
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
            throw new DAOException("Erro ao buscar o produto " + id + ".", e);
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getBigDecimal("preco"),
                rs.getBoolean("ativo"));
    }
}
